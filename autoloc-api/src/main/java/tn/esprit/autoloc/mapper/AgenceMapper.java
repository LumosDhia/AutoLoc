package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;

@Component
public class AgenceMapper {

    public AgenceResponse toResponse(Agence e) {
        return new AgenceResponse(
                e.getIdAgence(),
                e.getNom(),
                e.getVille(),
                e.getAdresse(),
                e.getTelephone());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Agence toEntity(AgenceRequest r) {
        Agence e = new Agence();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Agence e, AgenceRequest r) {
        e.setNom(r.nom());
        e.setVille(r.ville());
        e.setAdresse(r.adresse());
        e.setTelephone(r.telephone());
    }
}
