package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Component
public class VehiculeMapper {

    public VehiculeResponse toResponse(Vehicule e) {
        return new VehiculeResponse(
                e.getIdVehicule(),
                e.getImmatriculation(),
                e.getMarque(),
                e.getModele(),
                e.getCategorie(),
                e.getTarifJournalier(),
                e.getStatut(),
                e.getAgence() == null ? null : e.getAgence().getIdAgence(),
                e.getEquipements().stream().map(Equipement::getIdEquipement).toList());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Vehicule toEntity(VehiculeRequest r) {
        Vehicule e = new Vehicule();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Vehicule e, VehiculeRequest r) {
        e.setImmatriculation(r.immatriculation());
        e.setMarque(r.marque());
        e.setModele(r.modele());
        e.setCategorie(r.categorie());
        e.setTarifJournalier(r.tarifJournalier());
        e.setStatut(r.statut());
    }
}
