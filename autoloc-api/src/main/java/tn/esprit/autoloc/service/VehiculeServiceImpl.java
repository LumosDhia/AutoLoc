package tn.esprit.autoloc.service;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional
    public VehiculeResponse create(VehiculeRequest r) {
        Vehicule vehicule = vehiculeMapper.toEntity(r);
        vehicule.setAgence(resoudreAgence(r.agenceId()));
        vehicule.setEquipements(resoudreEquipements(r.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse findById(Long id) {
        return vehiculeMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public VehiculeResponse update(Long id, VehiculeRequest r) {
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
