package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
public class ReservationMapper {

    public ReservationResponseDTO toResponse(Reservation e) {
        return new ReservationResponseDTO(
                e.getIdReservation(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getStatut(),
                e.getVehicule() == null ? null : e.getVehicule().getIdVehicule(),
                e.getClient() == null ? null : e.getClient().getIdClient(),
                e.getContrat() == null ? null : e.getContrat().getIdContrat());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Reservation toEntity(ReservationRequest r) {
        Reservation e = new Reservation();
        updateEntity(e, r);
        return e;
    }

    /** Partie « réservation » de la requête réservation + contrat. */
    public Reservation toEntity(ReservationWithContratRequestDTO r) {
        Reservation e = new Reservation();
        e.setDateDebut(r.dateDebut());
        e.setDateFin(r.dateFin());
        e.setStatut(r.statut());
        return e;
    }

    public void updateEntity(Reservation e, ReservationRequest r) {
        e.setDateDebut(r.dateDebut());
        e.setDateFin(r.dateFin());
        e.setStatut(r.statut());
    }
}
