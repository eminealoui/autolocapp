package tn.esprit.autoloc.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // Atelier 6 : recherche par immatriculation (affectation d'une maintenance)
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // Atelier 8 (JPQL) : vehicules DISPONIBLES d'une ville et d'une categorie, sans reservation (non annulee)
    // qui chevauche la periode [dateDebut, dateFin]. Deux periodes se chevauchent si
    // debut1 <= fin2 et fin1 >= debut2.
    @Query("select v from Vehicule v join v.agence a "
            + "where lower(a.ville) = lower(:ville) and v.categorie = :categorie "
            + "and v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE "
            + "and not exists (select r.idReservation from Reservation r where r.vehicule = v "
            + "and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE "
            + "and r.dateDebut <= :dateFin and r.dateFin >= :dateDebut) "
            + "order by v.idVehicule")
    List<Vehicule> findDisponibles(@Param("ville") String ville,
                                   @Param("categorie") CategorieVehicule categorie,
                                   @Param("dateDebut") LocalDate dateDebut,
                                   @Param("dateFin") LocalDate dateFin);
}
