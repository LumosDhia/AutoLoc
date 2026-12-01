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
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

/**
 * Chaque jour à 1h du matin, clôture les locations terminées : les réservations
 * confirmées dont la date de fin est passée passent au statut TERMINEE et leur
 * véhicule redevient DISPONIBLE.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    @Value("${autoloc.scheduler.zone:Africa/Tunis}")
    private ZoneId zone;

    @Scheduled(cron = "${autoloc.scheduler.fin-location.cron:0 0 1 * * *}",
            zone = "${autoloc.scheduler.zone:Africa/Tunis}")
    @Transactional
    public void cloturerLocationsTerminees() {
        cloturerLocationsTerminees(LocalDate.now(zone));
    }

    @Transactional
    public List<Reservation> cloturerLocationsTerminees(LocalDate aujourdhui) {
        List<Reservation> terminees =
                reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);

        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            // Un véhicule parti en maintenance garde ce statut.
            if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
            }
            log.info("[Scheduler véhicules] Réservation #{} terminée, véhicule {} : {}",
                    reservation.getIdReservation(),
                    vehicule != null ? vehicule.getImmatriculation() : "non affecté",
                    vehicule != null ? vehicule.getStatut() : "-");
        }
        log.info("[Scheduler véhicules] {} location(s) clôturée(s)", terminees.size());
        return terminees;
    }
}
