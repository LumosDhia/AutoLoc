package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.StatutReservation;

/** Données pour créer une réservation et son contrat en une seule opération (Atelier 7). */
public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,
        @NotNull(message = "Le statut est obligatoire")
        StatutReservation statut,
        @NotNull(message = "L’identifiant du véhicule est obligatoire")
        Long vehiculeId,
        @NotNull(message = "L’identifiant du client est obligatoire")
        Long clientId,
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,
        /** Facultatif : calculé à partir du tarif journalier du véhicule s'il est absent. */
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Le montant est limité à 8 chiffres et 2 décimales")
        BigDecimal montantTotal,
        boolean valide) {
}
