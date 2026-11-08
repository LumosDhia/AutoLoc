package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,
        @Size(max = 255, message = "La description est limité à 255 caractères")
        String description,
        @NotNull(message = "L’identifiant du véhicule est obligatoire")
        Long vehiculeId) {
}
