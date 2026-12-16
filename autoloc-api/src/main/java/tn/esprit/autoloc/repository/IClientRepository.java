package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.TopClientDTO(c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Client c JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC, c.idClient
            """)
    List<TopClientDTO> findTopClientsParNombreReservations(Pageable pageable);
}
