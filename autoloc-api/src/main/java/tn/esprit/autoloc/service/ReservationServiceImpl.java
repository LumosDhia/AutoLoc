package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequest r) {
        valider(r);
        Reservation reservation = reservationMapper.toEntity(r);
        reservation.setVehicule(resoudreVehicule(r.vehiculeId()));
        reservation.setClient(resoudreClient(r.clientId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequest r) {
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

    // ----- Atelier 7 : affectations

    /** ManyToOne : Reservation est le côté propriétaire (id_client), l'affectation se fait donc sur la réservation. */
    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = trouver(idReservation);
        List<Client> clients = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom);
        }
        if (clients.size() > 1) {
            throw new IllegalStateException("Plusieurs clients s'appellent " + nom + " " + prenom + " : affectation ambiguë");
        }
        Client client = clients.get(0);

        // côté inverse (Client.reservations) mis à jour pour garder la relation bidirectionnelle cohérente
        if (reservation.getClient() != null) {
            reservation.getClient().getReservations().remove(reservation);
        }
        reservation.setClient(client);
        client.getReservations().add(reservation);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    /**
     * Crée la réservation puis son contrat dans une seule transaction.
     * OneToOne : Contrat est le côté propriétaire (id_reservation), c'est lui qui reçoit la réservation.
     */
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO r) {
        if (r.dateFin().isBefore(r.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
        Reservation reservation = reservationMapper.toEntity(r);
        reservation.setVehicule(resoudreVehicule(r.vehiculeId()));
        reservation.setClient(resoudreClient(r.clientId()));
        reservation = reservationRepository.save(reservation);
        reservation.getClient().getReservations().add(reservation);
        reservation.getVehicule().getReservations().add(reservation);

        Contrat contrat = contratMapper.toEntity(r);
        if (contrat.getMontantTotal() == null) {
            contrat.setMontantTotal(calculerMontant(reservation));
        }
        contrat.setReservation(reservation);
        contratRepository.save(contrat);
        reservation.setContrat(contrat); // garde les deux côtés cohérents en mémoire

        return reservationMapper.toResponse(reservation);
    }

    /** Montant = tarif journalier x nombre de jours (au moins 1). */
    private BigDecimal calculerMontant(Reservation reservation) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()));
        return reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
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
