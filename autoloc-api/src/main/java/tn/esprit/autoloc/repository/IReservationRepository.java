package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Première réservation sur cette période qui n'a pas encore de contrat. */
    Optional<Reservation> findFirstByDateDebutAndDateFinAndContratIsNull(LocalDate dateDebut, LocalDate dateFin);

    /** Réservations au statut donné dont la date de fin est passée. */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    /** Atelier 9, keyword : réservations d'un client pour un véhicule, fin comprise entre deux dates. */
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);
}
