package tn.esprit.autoloc.web.dto;

public record TopClientDTO(
        Long idClient,
        String nom,
        String prenom,
        Long nbReservations) {
}
