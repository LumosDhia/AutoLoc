package tn.esprit.autoloc.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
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

    /** Atelier 9, keyword : les contrats d'un client, par son nom et son prénom. */
    List<Contrat> findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(String nom, String prenom);

    /** Atelier 9, JPQL : contrats valides dont l'échéance (fin de réservation) tombe avant la limite. */
    @Query("""
            SELECT c FROM Contrat c
            WHERE c.valide = true AND c.reservation.dateFin BETWEEN :debut AND :limite
            ORDER BY c.reservation.dateFin
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut, @Param("limite") LocalDate limite);
}
