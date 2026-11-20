package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.PaiementRequest;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;
    private final IReservationRepository reservationRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public ContratDTO create(ContratRequest r) {
        Contrat contrat = contratMapper.toEntity(r);
        contrat.setReservation(resoudreReservation(r.reservationId()));
        if (r.paiements() != null) {
            for (PaiementRequest p : r.paiements()) {
                Paiement paiement = paiementMapper.toEntity(p);
                paiement.setContrat(contrat);
                contrat.getPaiements().add(paiement);
            }
        }
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ContratDTO update(Long id, ContratRequest r) {
        Contrat contrat = trouver(id);
        contratMapper.updateEntity(contrat, r);
        contrat.setReservation(resoudreReservation(r.reservationId()));
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Contrat contrat = trouver(id);
        // la reservation chargee pointe encore vers le contrat : on rompt le lien avant la suppression
        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }
        contratRepository.delete(contrat);
    }

    // ----- Atelier 7 : affectations

    /**
     * OneToOne : Contrat est le côté propriétaire (id_reservation).
     * Le contrat est retrouvé par sa date de signature, la réservation par sa période ;
     * seuls un contrat et une réservation encore libres peuvent être liés.
     */
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        Contrat contrat = contratRepository.findFirstByDateSignatureAndReservationIsNull(dateSignature)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun contrat non affecté signé le " + dateSignature));
        Reservation reservation = reservationRepository.findFirstByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune réservation sans contrat du " + dateDebut + " au " + dateFin));
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    private Contrat trouver(Long id) {
        return contratRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation resoudreReservation(Long id) {
        if (id == null) {
            return null;
        }
        return reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
