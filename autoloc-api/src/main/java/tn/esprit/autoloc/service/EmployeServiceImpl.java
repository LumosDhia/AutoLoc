package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final EmployeMapper employeMapper;
    private final IAgenceRepository agenceRepository;

    @Override
    @Transactional
    public EmployeResponse create(EmployeRequest r) {
        Employe employe = employeMapper.toEntity(r);
        employe.setAgence(resoudreAgence(r.agenceId()));
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeResponse findById(Long id) {
        return employeMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeResponse> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public EmployeResponse update(Long id, EmployeRequest r) {
        Employe employe = trouver(id);
        employeMapper.updateEntity(employe, r);
        employe.setAgence(resoudreAgence(r.agenceId()));
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    private Employe trouver(Long id) {
        return employeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    private Agence resoudreAgence(Long id) {
        return agenceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
