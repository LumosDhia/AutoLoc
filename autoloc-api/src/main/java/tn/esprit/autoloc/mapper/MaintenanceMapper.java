package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;

@Component
public class MaintenanceMapper {

    public MaintenanceResponse toResponse(Maintenance e) {
        return new MaintenanceResponse(
                e.getIdMaintenance(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getDescription(),
                e.getVehicule() == null ? null : e.getVehicule().getIdVehicule());
    }

    /** Copie les champs simples ; les associations sont résolues par le service. */
    public Maintenance toEntity(MaintenanceRequest r) {
        Maintenance e = new Maintenance();
        updateEntity(e, r);
        return e;
    }

    public void updateEntity(Maintenance e, MaintenanceRequest r) {
        e.setDateDebut(r.dateDebut());
        e.setDateFin(r.dateFin());
        e.setDescription(r.description());
    }
}
