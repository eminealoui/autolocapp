# Atelier 8 — Requêtes keyword et JPQL

Toutes les requêtes sont déclarées dans les interfaces `repository/I…Repository`, appelées par la couche service
(retour en DTO) et exposées par un endpoint REST. Les paramètres manquants ou invalides renvoient `400`
(gestion centralisée par `GlobalExceptionHandler`).

## 1. Requêtes keyword (Spring Data *derived queries*)

Spring Data génère la requête à partir du nom de la méthode.

| # | Besoin | Méthode du repository | Endpoint |
|---|---|---|---|
| 1 | Contrats d'un client (nom + prénom) | `IContratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)` | `GET /api/contrats/par-client?nom=&prenom=` |
| 2 | Réservations d'un client pour un véhicule, date de fin entre deux dates, tri décroissant | `IReservationRepository.findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, debut, fin)` | `GET /api/reservations/recherche?idClient=&idVehicule=&dateDebut=&dateFin=` |
| 3 | Agences ayant un contrat dont le montant total dépasse un montant | `IAgenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)` | `GET /api/agences/contrat-superieur?montant=` |

Lecture des noms : `findBy` + chemin de propriétés (`Reservation` → `Client` → `Nom`), `IgnoreCase` (insensible à la
casse), `And` (conjonction), `Between` (bornes incluses), `OrderByDateFinDesc` (tri), `GreaterThan` (strict),
`Distinct` (une agence n'apparaît qu'une fois même avec plusieurs contrats). Le `_` sépare explicitement les niveaux
de propriété quand le nom serait ambigu.

## 2. Requêtes JPQL (`@Query`)

| # | Besoin | Repository | Endpoint |
|---|---|---|---|
| 1 | Véhicules disponibles (ville, catégorie, période) sans réservation chevauchante | `IVehiculeRepository.findDisponibles` | `GET /api/vehicules/disponibles?ville=&categorie=&dateDebut=&dateFin=` |
| 2 | Chiffre d'affaires par agence | `IAgenceRepository.chiffreAffairesParAgence` | `GET /api/agences/chiffre-affaires` |
| 3 | Contrats arrivant à échéance sous N heures | `IContratRepository.findEcheanceEntre` (via `ContratServiceImpl`) | `GET /api/contrats/echeance?heures=48` |
| 4 | Top 5 des clients par nombre de réservations | `IClientRepository.findTopClientsParNombreReservations(Pageable)` | `GET /api/clients/top-reservations` |

```java
// 1. disponibilite : NOT EXISTS d'une reservation (non annulee) qui chevauche [dateDebut, dateFin]
@Query("select v from Vehicule v join v.agence a "
     + "where lower(a.ville) = lower(:ville) and v.categorie = :categorie "
     + "and v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE "
     + "and not exists (select r.idReservation from Reservation r where r.vehicule = v "
     + "and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE "
     + "and r.dateDebut <= :dateFin and r.dateFin >= :dateDebut) order by v.idVehicule")

// 2. chiffre d'affaires : projection directe dans un record (select new ...)
@Query("select new tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal)) "
     + "from Agence a join a.vehicules v join v.reservations r join r.contrat c "
     + "group by a.idAgence, a.nom order by sum(c.montantTotal) desc")

// 4. top clients : count + group by, limite par Pageable (PageRequest.of(0, 5))
@Query("select new tn.esprit.autoloc.dto.ClientReservationsDTO(c.idClient, c.nom, c.prenom, count(r)) "
     + "from Client c join c.reservations r group by c.idClient, c.nom, c.prenom "
     + "order by count(r) desc, c.idClient")
```

Points à retenir :

- **Chevauchement** : deux périodes se chevauchent si `debut1 <= fin2` **et** `fin1 >= debut2` ; une réservation
  annulée ne bloque pas le véhicule.
- **Chiffre d'affaires** : jointures internes → seules les agences ayant au moins un contrat apparaissent.
- **Échéance sous N heures** : un contrat n'a pas de date de fin propre, son échéance est la date de fin de sa
  réservation (comme pour l'Atelier 7). On cherche `aujourd'hui <= dateFin <= (maintenant + N heures).date`,
  réservations `ANNULEE`/`TERMINEE` exclues. La requête JPQL réutilisée est `findEcheanceEntre`.
- **Top 5** : `Pageable` plutôt que `limit` (inexistant en JPQL standard).

## 3. Tests

Dossiers Postman : *Préparation des données (Atelier 8)* (crée agence, 2 véhicules, client, 3 réservations avec contrat),
*Requêtes keyword (Atelier 8)* et *Requêtes JPQL (Atelier 8)* — à lancer dans l'ordre (Run collection). Chaque requête
vérifie le statut, le contenu, le tri et les cas d'erreur (400/404). Swagger UI : sections *Contrats*, *Réservations*,
*Agences*, *Véhicules*, *Clients*.
