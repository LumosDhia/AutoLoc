package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public ContratDTO toResponse(Contrat e) {
        return new ContratDTO(
                e.getIdContrat(),
                e.getDateSignature(),
                e.getMontantTotal(),
                e.isValide(),
                e.getReservation() == null ? null : e.getReservation().getIdReservation(),
                e.getPaiements().stream().map(paiementMapper::toResponse).toList());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Contrat toEntity(ContratRequest r) {
        Contrat e = new Contrat();
        updateEntity(e, r);
        return e;
    }

    /** Partie « contrat » de la requête réservation + contrat (le montant est fixé par le service). */
    public Contrat toEntity(ReservationWithContratRequestDTO r) {
        Contrat e = new Contrat();
        e.setDateSignature(r.dateSignature());
        e.setMontantTotal(r.montantTotal());
        e.setValide(r.valide());
        return e;
    }

    public void updateEntity(Contrat e, ContratRequest r) {
        e.setDateSignature(r.dateSignature());
        e.setMontantTotal(r.montantTotal());
        e.setValide(r.valide());
    }
}
