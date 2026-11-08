package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;

    @Override
    @Transactional
    public ReservationResponse create(ReservationRequest r) {
        valider(r);
        Reservation reservation = reservationMapper.toEntity(r);
        reservation.setVehicule(resoudreVehicule(r.vehiculeId()));
        reservation.setClient(resoudreClient(r.clientId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ReservationResponse update(Long id, ReservationRequest r) {
        valider(r);
        Reservation reservation = trouver(id);
        reservationMapper.updateEntity(reservation, r);
        reservation.setVehicule(resoudreVehicule(r.vehiculeId()));
        reservation.setClient(resoudreClient(r.clientId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    private Reservation trouver(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Vehicule resoudreVehicule(Long id) {
        return vehiculeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Client resoudreClient(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private void valider(ReservationRequest r) {
        if (r.dateFin() != null && r.dateDebut() != null && r.dateFin().isBefore(r.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
    }
}
