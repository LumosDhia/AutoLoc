package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Component
public class EmployeMapper {

    public EmployeResponse toResponse(Employe e) {
        return new EmployeResponse(
                e.getIdEmploye(),
                e.getNom(),
                e.getPrenom(),
                e.getRole(),
                e.getAgence() == null ? null : e.getAgence().getIdAgence());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Employe toEntity(EmployeRequest r) {
        Employe e = new Employe();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Employe e, EmployeRequest r) {
        e.setNom(r.nom());
        e.setPrenom(r.prenom());
        e.setRole(r.role());
    }
}
