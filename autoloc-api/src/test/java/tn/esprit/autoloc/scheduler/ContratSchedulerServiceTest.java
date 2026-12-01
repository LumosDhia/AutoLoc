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
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IContratRepository;

@ExtendWith(MockitoExtension.class)
class ContratSchedulerServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private ContratSchedulerService service;

    @Test
    void cherche_les_contrats_dont_la_fin_est_dans_les_48_heures() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(5L);
        reservation.setDateFin(AUJOURDHUI.plusDays(2));
        Contrat contrat = new Contrat();
        contrat.setIdContrat(9L);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        when(contratRepository.findByValideTrueAndReservationDateFinBetween(AUJOURDHUI, AUJOURDHUI.plusDays(2)))
                .thenReturn(List.of(contrat));

        assertThat(service.identifierContratsArrivantAEcheance(AUJOURDHUI)).containsExactly(contrat);
    }

    @Test
    void liste_vide_si_aucun_contrat_proche() {
        when(contratRepository.findByValideTrueAndReservationDateFinBetween(AUJOURDHUI, AUJOURDHUI.plusDays(2)))
                .thenReturn(List.of());

        assertThat(service.identifierContratsArrivantAEcheance(AUJOURDHUI)).isEmpty();
    }
}
