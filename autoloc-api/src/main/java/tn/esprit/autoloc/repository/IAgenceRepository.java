package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /** Atelier 9, keyword : agences ayant au moins un contrat d'un montant supérieur au seuil. */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    /** Atelier 9, JPQL : chiffre d'affaires par agence (contrats des véhicules de l'agence). */
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesDTO(a.idAgence, a.nom, SUM(c.montantTotal))
            FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffairesDTO> chiffreAffairesParAgence();
}
