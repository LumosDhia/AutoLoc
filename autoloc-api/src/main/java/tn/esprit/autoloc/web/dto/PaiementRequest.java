package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.ModePaiement;

public record PaiementRequest(
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "Le montant est limité à 8 chiffres et 2 décimales")
        BigDecimal montant,
        @NotNull(message = "La date de paiement est obligatoire")
        LocalDate datePaiement,
        @NotNull(message = "Le mode de paiement est obligatoire")
        ModePaiement modePaiement) {
}
