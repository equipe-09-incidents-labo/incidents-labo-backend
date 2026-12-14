package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

    @Mock
    private LocalRepository localRepository;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private StatistiquesService service;

    @Test
    void calculerPourLocal_calculeOuvertsTempsMoyenEtPosteLePlusSignale() {
        // Arrange
        Local local = new Local(1L, "S-021", "S");
        Poste poste1 = new Poste(10L, "Poste 1", Etat.FONCTIONNEL, 1L);
        Poste poste2 = new Poste(20L, "Poste 2", Etat.HORS_SERVICE, 1L);

        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 10, 0);
        Incident resolu = new Incident(1L, "Écran", Priorite.HAUTE, Statut.RESOLU, 20L, debut, "Alice");
        resolu.setDateResolution(debut.plusHours(4));
        Incident ouvert1 = new Incident(2L, "Souris", Priorite.BASSE, Statut.OUVERT, 20L, debut, null);
        Incident ouvert2 = new Incident(3L, "Clavier", Priorite.MOYENNE, Statut.EN_COURS, 10L, debut, "Bob");

        when(localRepository.findById(1L)).thenReturn(Optional.of(local));
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of(poste1, poste2));
        when(incidentRepository.findAll()).thenReturn(List.of(resolu, ouvert1, ouvert2));

        // Act
        StatistiquesLocal stats = service.calculerPourLocal(1L);

        // Assert
        assertEquals("S-021", stats.nomLocal());
        assertEquals(3, stats.totalIncidents());
        assertEquals(2, stats.incidentsOuverts());
        assertEquals(4.0, stats.tempsMoyenResolutionHeures());
        assertEquals("Poste 2", stats.posteLePlusSignale());
    }

    @Test
    void calculerPourLocal_sansIncident_retourneZerosEtAucun() {
        // Arrange
        Local local = new Local(2L, "S-028", "S");
        when(localRepository.findById(2L)).thenReturn(Optional.of(local));
        when(posteRepository.findByLocalId(2L)).thenReturn(List.of());
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        StatistiquesLocal stats = service.calculerPourLocal(2L);

        // Assert
        assertEquals(0, stats.totalIncidents());
        assertEquals(0, stats.incidentsOuverts());
        assertEquals(0.0, stats.tempsMoyenResolutionHeures());
        assertEquals("Aucun", stats.posteLePlusSignale());
    }

    @Test
    void calculerPourLocal_localInexistant_lanceRessourceIntrouvableException() {
        // Arrange
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.calculerPourLocal(99L));
    }

    @Test
    void calculerPourTousLesLocaux_retourneUneEntreeParLocal() {
        // Arrange
        Local local1 = new Local(1L, "S-021", "S");
        Local local2 = new Local(2L, "S-028", "S");
        when(localRepository.findAll()).thenReturn(List.of(local1, local2));
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of());
        when(posteRepository.findByLocalId(2L)).thenReturn(List.of());
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        List<StatistiquesLocal> resultat = service.calculerPourTousLesLocaux();

        // Assert
        assertEquals(2, resultat.size());
        assertEquals("S-021", resultat.get(0).nomLocal());
        assertEquals("S-028", resultat.get(1).nomLocal());
    }
}
