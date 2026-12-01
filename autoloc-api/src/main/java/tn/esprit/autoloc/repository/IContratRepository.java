package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /** Premier contrat signé à cette date et pas encore affecté à une réservation. */
    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    /** Contrats valides dont la réservation se termine entre les deux dates (incluses). */
    List<Contrat> findByValideTrueAndReservationDateFinBetween(LocalDate debut, LocalDate fin);
}
