package ca.cegep.incidents.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.model.Incident;

class IncidentRepositoryTest {

    private final IncidentRepository repository = new IncidentRepository();

    @Test
    void findAll_retourneLesIncidentsInitiaux() {
        List<Incident> incidents = repository.findAll();

        assertEquals(2, incidents.size());
    }

    @Test
    void save_assigneUnIdQuandAbsent() {
        Incident incident = new Incident(null, "Test", Priorite.BASSE, Statut.OUVERT, 1L, LocalDateTime.now(), null);

        Incident sauvegarde = repository.save(incident);

        assertNotNull(sauvegarde.getId());
    }

    @Test
    void findById_retourneVideQuandIdInconnu() {
        Optional<Incident> resultat = repository.findById(999L);

        assertTrue(resultat.isEmpty());
    }

    @Test
    void deleteById_retireLIncidentDeLaListe() {
        Incident incident = repository.save(
                new Incident(null, "À supprimer", Priorite.BASSE, Statut.OUVERT, 1L, LocalDateTime.now(), null));

        repository.deleteById(incident.getId());

        assertTrue(repository.findById(incident.getId()).isEmpty());
    }
}
