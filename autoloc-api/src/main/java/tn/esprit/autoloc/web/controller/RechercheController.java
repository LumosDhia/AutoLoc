package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IRechercheService;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Tag(name = "Recherches", description = "Atelier 9 : keywords et JPQL")
@RestController
@RequestMapping("/recherches")
@RequiredArgsConstructor
public class RechercheController {

    private final IRechercheService rechercheService;

    @Operation(summary = "Keyword : contrats d'un client (nom, prénom)")
    @GetMapping("/contrats-client")
    public List<ContratDTO> contratsDuClient(@RequestParam String nom, @RequestParam String prenom) {
        return rechercheService.contratsDuClient(nom, prenom);
    }

    @Operation(summary = "Keyword : réservations d'un client pour un véhicule, fin entre deux dates, décroissant")
    @GetMapping("/reservations-client-vehicule")
    public List<ReservationResponseDTO> reservationsClientVehicule(
            @RequestParam Long idClient, @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return rechercheService.reservationsClientVehicule(idClient, idVehicule, debut, fin);
    }

    @Operation(summary = "Keyword : agences ayant un contrat supérieur à un montant")
    @GetMapping("/agences-contrat-superieur")
    public List<AgenceResponse> agences(@RequestParam BigDecimal montant) {
        return rechercheService.agencesAvecContratSuperieurA(montant);
    }

    @Operation(summary = "JPQL : véhicules disponibles (ville, catégorie, période)")
    @GetMapping("/vehicules-disponibles")
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam String ville, @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return rechercheService.vehiculesDisponibles(ville, categorie, debut, fin);
    }

    @Operation(summary = "JPQL : chiffre d'affaires par agence")
    @GetMapping("/chiffre-affaires-agences")
    public List<ChiffreAffairesDTO> chiffreAffaires() {
        return rechercheService.chiffreAffairesParAgence();
    }

    @Operation(summary = "JPQL : contrats arrivant à échéance sous N heures")
    @GetMapping("/contrats-echeance")
    public List<ContratDTO> contratsEcheance(@RequestParam long heures) {
        return rechercheService.contratsArrivantAEcheance(heures);
    }
}
