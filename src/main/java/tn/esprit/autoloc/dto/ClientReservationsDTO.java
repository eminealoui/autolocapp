package tn.esprit.autoloc.dto;

// Resultat de la requete JPQL "top clients par nombre de reservations"
public record ClientReservationsDTO(Long idClient, String nom, String prenom, Long nbReservations) {
}
