package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import tn.esprit.autoloc.domain.RoleEmploye;

public record EmployeRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50, message = "Le nom est limité à 50 caractères")
        String nom,
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50, message = "Le prénom est limité à 50 caractères")
        String prenom,
        @NotNull(message = "Le rôle est obligatoire")
        RoleEmploye role,
        @NotNull(message = "L’identifiant de l’agence est obligatoire")
        Long agenceId) {
}
