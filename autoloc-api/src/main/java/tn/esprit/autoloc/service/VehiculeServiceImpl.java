package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;

    @Override
    @Transactional
    public VehiculeDTO create(VehiculeRequest r) {
        Vehicule vehicule = vehiculeMapper.toEntity(r);
        vehicule.setAgence(resoudreAgence(r.agenceId()));
        vehicule.setEquipements(resoudreEquipements(r.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public VehiculeDTO update(Long id, VehiculeRequest r) {
        Vehicule vehicule = trouver(id);
        vehiculeMapper.updateEntity(vehicule, r);
        vehicule.setAgence(resoudreAgence(r.agenceId()));
        vehicule.setEquipements(resoudreEquipements(r.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    // ----- Atelier 7 : affectations

    /** ManyToMany : Vehicule est le côté propriétaire (@JoinTable vehicule_equipement). */
    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = trouver(idVehicule);
        Equipement equipement = resoudreEquipement(idEquipement);
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        if (vehicule.getEquipements().contains(equipement)) {
            throw new IllegalStateException("L'équipement " + idEquipement + " est déjà affecté au véhicule " + idVehicule);
        }
        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule); // côté inverse, pour garder la relation cohérente en mémoire
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    /**
     * ManyToOne unidirectionnelle (Maintenance -> Vehicule) : l'affectation se fait sur la maintenance,
     * seule entité qui porte la référence. Si la maintenance est en cours, le véhicule passe au statut MAINTENANCE.
     */
    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Maintenance maintenance = maintenanceRepository.findFirstByDescription(description)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable : " + description));
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + immatriculation));
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        LocalDate aujourdhui = LocalDate.now();
        if (!aujourdhui.isBefore(maintenance.getDateDebut()) && !aujourdhui.isAfter(maintenance.getDateFin())) {
            vehicule.setStatut(StatutVehicule.MAINTENANCE);
        }
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    private Vehicule trouver(Long id) {
        return vehiculeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence resoudreAgence(Long id) {
        return agenceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private List<Equipement> resoudreEquipements(List<Long> ids) {
        List<Equipement> resultat = new ArrayList<>();
        if (ids != null) {
            for (Long id : ids) {
                resultat.add(resoudreEquipement(id));
            }
        }
        return resultat;
    }

    private Equipement resoudreEquipement(Long id) {
        return equipementRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
