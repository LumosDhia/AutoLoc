package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public ContratResponse toResponse(Contrat e) {
        return new ContratResponse(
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

    public void updateEntity(Contrat e, ContratRequest r) {
        e.setDateSignature(r.dateSignature());
        e.setMontantTotal(r.montantTotal());
        e.setValide(r.valide());
    }
}
