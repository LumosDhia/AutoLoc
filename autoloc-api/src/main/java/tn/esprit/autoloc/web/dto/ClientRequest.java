package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ClientRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50, message = "Le nom est limité à 50 caractères")
        String nom,
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50, message = "Le prénom est limité à 50 caractères")
        String prenom,
        @NotBlank(message = "L’e-mail est obligatoire")
        @Email(message = "L’e-mail n’est pas valide")
        @Size(max = 100, message = "L’e-mail est limité à 100 caractères")
        String email,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "Téléphone invalide (8 à 20 chiffres)")
        String telephone,
        @NotBlank(message = "Le numéro de permis est obligatoire")
        @Size(max = 20, message = "Le numéro de permis est limité à 20 caractères")
        String numPermis,
        @NotNull(message = "La date d’inscription est obligatoire")
        @PastOrPresent(message = "La date d’inscription ne peut pas être dans le futur")
        LocalDate dateInscription) {
}
