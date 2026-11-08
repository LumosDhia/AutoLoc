package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratRequest(
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,
        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Le montant est limité à 8 chiffres et 2 décimales")
        BigDecimal montantTotal,
        boolean valide,
        Long reservationId,
        @Valid List<PaiementRequest> paiements) {
}
