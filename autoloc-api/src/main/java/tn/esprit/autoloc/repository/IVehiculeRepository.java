package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.domain.CategorieVehicule;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * Atelier 9, JPQL : véhicules d'une ville et d'une catégorie, hors maintenance, sans réservation
     * non annulée qui chevauche la période demandée.
     */
    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.agence.ville = :ville AND v.categorie = :categorie
              AND v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE
              AND NOT EXISTS (SELECT r.idReservation FROM Reservation r
                              WHERE r.vehicule = v
                                AND r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                                AND r.dateDebut <= :fin AND r.dateFin >= :debut)
            """)
    List<Vehicule> findDisponibles(@Param("ville") String ville, @Param("categorie") CategorieVehicule categorie,
                                   @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
