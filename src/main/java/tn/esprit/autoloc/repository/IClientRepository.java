package tn.esprit.autoloc.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.dto.ClientReservationsDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {

    // Atelier 6 : recherche par nom et prenom (affectation d'une reservation a un client)
    Optional<Client> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    // Atelier 8 (JPQL) : clients classes par nombre de reservations (decroissant).
    // Le Pageable limite le nombre de lignes : PageRequest.of(0, 5) donne le top 5.
    @Query("select new tn.esprit.autoloc.dto.ClientReservationsDTO(c.idClient, c.nom, c.prenom, count(r)) "
            + "from Client c join c.reservations r "
            + "group by c.idClient, c.nom, c.prenom "
            + "order by count(r) desc, c.idClient")
    List<ClientReservationsDTO> findTopClientsParNombreReservations(Pageable pageable);
}
