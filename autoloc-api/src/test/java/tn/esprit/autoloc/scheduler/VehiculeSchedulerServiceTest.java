package tn.esprit.autoloc.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

@ExtendWith(MockitoExtension.class)
class VehiculeSchedulerServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private VehiculeSchedulerService service;

    @Test
    void cloture_les_reservations_terminees_et_libere_les_vehicules() {
        Vehicule loue = vehicule("123 TU 4567", StatutVehicule.LOUE);
        Reservation reservation = reservation(1L, loue);
        when(reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, AUJOURDHUI))
                .thenReturn(List.of(reservation));

        List<Reservation> cloturees = service.cloturerLocationsTerminees(AUJOURDHUI);

        assertThat(cloturees).containsExactly(reservation);
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(loue.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
    }

    @Test
    void un_vehicule_en_maintenance_garde_son_statut() {
        Vehicule enMaintenance = vehicule("200 TU 1000", StatutVehicule.MAINTENANCE);
        Reservation reservation = reservation(2L, enMaintenance);
        when(reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, AUJOURDHUI))
                .thenReturn(List.of(reservation));

        service.cloturerLocationsTerminees(AUJOURDHUI);

        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(enMaintenance.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE);
    }

    @Test
    void ne_fait_rien_sans_location_terminee() {
        when(reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, AUJOURDHUI))
                .thenReturn(List.of());

        assertThat(service.cloturerLocationsTerminees(AUJOURDHUI)).isEmpty();
    }

    private static Vehicule vehicule(String immatriculation, StatutVehicule statut) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immatriculation);
        v.setStatut(statut);
        return v;
    }

    private static Reservation reservation(Long id, Vehicule vehicule) {
        Reservation r = new Reservation();
        r.setIdReservation(id);
        r.setDateDebut(AUJOURDHUI.minusDays(4));
        r.setDateFin(AUJOURDHUI.minusDays(1));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setVehicule(vehicule);
        return r;
    }
}
