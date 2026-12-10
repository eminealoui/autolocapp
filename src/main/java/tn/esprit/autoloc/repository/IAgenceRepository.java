package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Atelier 8 (requete keyword) : agences ayant au moins un contrat dont le montant total depasse un montant
    // (chemin Agence -> vehicules -> reservations -> contrat -> montantTotal ; Distinct evite les doublons)
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    // Atelier 8 (JPQL) : chiffre d'affaires par agence = somme des montants des contrats de ses vehicules
    @Query("select new tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal)) "
            + "from Agence a join a.vehicules v join v.reservations r join r.contrat c "
            + "group by a.idAgence, a.nom "
            + "order by sum(c.montantTotal) desc")
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
