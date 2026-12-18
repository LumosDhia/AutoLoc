package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RechercheServiceImpl implements IRechercheService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> contratsDuClient(String nom, String prenom) {
        return contratRepository
                .findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)
                .stream().map(contratMapper::toResponse).toList();
    }

    @Override
    public List<ReservationResponseDTO> reservationsClientVehicule(Long idClient, Long idVehicule,
                                                                   LocalDate debut, LocalDate fin) {
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, debut, fin)
                .stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    public List<AgenceResponse> agencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    public List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                  LocalDate debut, LocalDate fin) {
        return vehiculeRepository.findDisponibles(ville, categorie, debut, fin)
                .stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public List<ChiffreAffairesDTO> chiffreAffairesParAgence() {
        return agenceRepository.chiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> contratsArrivantAEcheance(long heures) {
        // les dates de réservation n'ont pas d'heure : on retient le jour atteint dans N heures
        LocalDateTime maintenant = LocalDateTime.now(ZoneId.of("Africa/Tunis"));
        return contratRepository
                .findContratsArrivantAEcheance(maintenant.toLocalDate(), maintenant.plusHours(heures).toLocalDate())
                .stream().map(contratMapper::toResponse).toList();
    }
}
