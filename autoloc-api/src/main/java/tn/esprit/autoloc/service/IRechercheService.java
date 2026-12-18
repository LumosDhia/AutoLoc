package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

/** Atelier 9 : recherches métier (keywords et JPQL). */
public interface IRechercheService {

    List<ContratDTO> contratsDuClient(String nom, String prenom);

    List<ReservationResponseDTO> reservationsClientVehicule(Long idClient, Long idVehicule,
                                                            LocalDate debut, LocalDate fin);

    List<AgenceResponse> agencesAvecContratSuperieurA(BigDecimal montant);

    List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin);

    List<ChiffreAffairesDTO> chiffreAffairesParAgence();

    List<ContratDTO> contratsArrivantAEcheance(long heures);
}
