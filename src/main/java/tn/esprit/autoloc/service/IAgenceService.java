package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.AgenceRequestDTO;
import java.math.BigDecimal;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceService {

    AgenceDTO create(AgenceRequestDTO request);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceRequestDTO request);

    void deleteById(Long id);

    // ---- Atelier 8 : requetes ----

    // Agences ayant un contrat dont le montant total est superieur au montant donne (requete keyword)
    List<AgenceDTO> findAgencesAvecContratSuperieurA(BigDecimal montant);

    // Chiffre d'affaires (somme des montants de contrats) par agence (JPQL)
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
