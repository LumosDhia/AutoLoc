package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientRequest;
import tn.esprit.autoloc.web.dto.ClientResponse;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client e) {
        return new ClientResponse(
                e.getIdClient(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getTelephone(),
                e.getNumPermis(),
                e.getDateInscription());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Client toEntity(ClientRequest r) {
        Client e = new Client();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Client e, ClientRequest r) {
        e.setNom(r.nom());
        e.setPrenom(r.prenom());
        e.setEmail(r.email());
        e.setTelephone(r.telephone());
        e.setNumPermis(r.numPermis());
        e.setDateInscription(r.dateInscription());
    }
}
