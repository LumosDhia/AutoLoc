package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;

public record EquipementRequest(
        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 50, message = "Le libellé est limité à 50 caractères")
        String libelle) {
}
