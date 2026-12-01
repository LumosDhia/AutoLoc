package tn.esprit.autoloc.scheduler;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IContratRepository;

/**
 * Tous les jours de la semaine (lundi à vendredi) à 7h, identifie les contrats
 * qui arrivent à échéance sous 48 heures.
 *
 * L'échéance d'un contrat est la date de fin de la réservation qu'il couvre :
 * sont retenus les contrats valides dont la réservation se termine aujourd'hui,
 * demain ou après-demain.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Value("${autoloc.scheduler.zone:Africa/Tunis}")
    private ZoneId zone;

    @Scheduled(cron = "${autoloc.scheduler.contrats-echeance.cron:0 0 7 * * MON-FRI}",
            zone = "${autoloc.scheduler.zone:Africa/Tunis}")
    @Transactional(readOnly = true)
    public void verifierContratsArrivantAEcheance() {
        identifierContratsArrivantAEcheance(LocalDate.now(zone));
    }

    @Transactional(readOnly = true)
    public List<Contrat> identifierContratsArrivantAEcheance(LocalDate aujourdhui) {
        LocalDate limite = aujourdhui.plusDays(2);
        List<Contrat> contrats = contratRepository.findByValideTrueAndReservationDateFinBetween(aujourdhui, limite);

        if (contrats.isEmpty()) {
            log.info("[Scheduler contrats] Aucun contrat n'arrive à échéance d'ici le {}", limite);
            return contrats;
        }
        log.warn("[Scheduler contrats] {} contrat(s) arrivent à échéance sous 48 heures :", contrats.size());
        for (Contrat contrat : contrats) {
            Reservation reservation = contrat.getReservation();
            log.warn("  - contrat #{} : réservation #{}, fin le {}, véhicule {}, client {}",
                    contrat.getIdContrat(),
                    reservation.getIdReservation(),
                    reservation.getDateFin(),
                    reservation.getVehicule() != null ? reservation.getVehicule().getImmatriculation() : "non affecté",
                    reservation.getClient() != null
                            ? reservation.getClient().getNom() + " " + reservation.getClient().getPrenom()
                            : "non affecté");
        }
        return contrats;
    }
}
