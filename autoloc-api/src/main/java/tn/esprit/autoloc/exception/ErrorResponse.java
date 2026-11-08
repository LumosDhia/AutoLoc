package tn.esprit.autoloc.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/** Corps JSON renvoyé pour toutes les erreurs de l'API. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int statut,
        String erreur,
        String message,
        Map<String, String> champs,
        String chemin,
        LocalDateTime horodatage) {
}
