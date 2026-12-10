package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

// Resultat de la requete JPQL "chiffre d'affaires par agence" (somme des montants des contrats)
public record ChiffreAffairesAgenceDTO(Long idAgence, String nomAgence, BigDecimal chiffreAffaires) {
}
