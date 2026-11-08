package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

public record VehiculeRequest(
        @NotBlank(message = "L’immatriculation est obligatoire")
        @Size(max = 20, message = "L’immatriculation est limité à 20 caractères")
        String immatriculation,
        @NotBlank(message = "La marque est obligatoire")
        @Size(max = 50, message = "La marque est limité à 50 caractères")
        String marque,
        @NotBlank(message = "Le modèle est obligatoire")
        @Size(max = 50, message = "Le modèle est limité à 50 caractères")
        String modele,
        @NotNull(message = "La catégorie est obligatoire")
        CategorieVehicule categorie,
        @NotNull(message = "Le tarif journalier est obligatoire")
        @PositiveOrZero(message = "Le tarif journalier ne peut pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Le tarif journalier est limité à 8 chiffres et 2 décimales")
        BigDecimal tarifJournalier,
        @NotNull(message = "Le statut est obligatoire")
        StatutVehicule statut,
        @NotNull(message = "L’identifiant de l’agence est obligatoire")
        Long agenceId,
        List<Long> equipementIds) {
}
