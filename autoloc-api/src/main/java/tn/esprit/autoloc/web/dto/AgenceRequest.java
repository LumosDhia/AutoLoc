package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;

public record AgenceRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom est limité à 100 caractères")
        String nom,
        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 50, message = "La ville est limité à 50 caractères")
        String ville,
        @NotBlank(message = "L’adresse est obligatoire")
        @Size(max = 150, message = "L’adresse est limité à 150 caractères")
        String adresse,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "Téléphone invalide (8 à 20 chiffres)")
        String telephone) {
}
