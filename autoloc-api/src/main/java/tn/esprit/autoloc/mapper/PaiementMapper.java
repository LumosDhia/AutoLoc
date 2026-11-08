package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementRequest;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Component
public class PaiementMapper {

    public PaiementResponse toResponse(Paiement e) {
        return new PaiementResponse(
                e.getIdPaiement(),
                e.getMontant(),
                e.getDatePaiement(),
                e.getModePaiement(),
                e.getContrat() == null ? null : e.getContrat().getIdContrat());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Paiement toEntity(PaiementRequest r) {
        Paiement e = new Paiement();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Paiement e, PaiementRequest r) {
        e.setMontant(r.montant());
        e.setDatePaiement(r.datePaiement());
        e.setModePaiement(r.modePaiement());
    }
}
