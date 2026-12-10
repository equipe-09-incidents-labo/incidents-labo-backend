package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private PosteRepository posteRepository;

    private IncidentService service;

    @BeforeEach
    void setUp() {
        service = new IncidentService(repository, posteRepository);
    }

    @Test
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, 10);
        assertEquals(4, delai);
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        Incident incidentFerme = new Incident(
                1L, "Écran noir", Priorite.HAUTE, Statut.FERME, 1L, LocalDateTime.now(), "Alice"
        );
        when(repository.findById(1L)).thenReturn(Optional.of(incidentFerme));

        assertThrows(IllegalStateException.class, () -> service.changerStatut(1L, Statut.EN_COURS));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        Poste posteExistant = new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L);
        when(posteRepository.findById(1L)).thenReturn(Optional.of(posteExistant));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.creer("Clavier brisé", Priorite.MOYENNE, 1L, null);

        assertEquals(Statut.OUVERT, resultat.getStatut());
        assertEquals(1L, resultat.getPosteId());
        verify(posteRepository).findById(1L);
        verify(repository).save(any(Incident.class));
    }

    @Test
    void creer_posteInexistant_lanceRessourceIntrouvableException() {
        when(posteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer("Écran noir", Priorite.HAUTE, 999L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_posteInexistant_lanceRessourceIntrouvableException() {
        Incident existant = new Incident(
                1L, "Ancien", Priorite.BASSE, Statut.OUVERT, 1L, LocalDateTime.now(), null
        );
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(posteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.modifier(1L, "Nouveau", Priorite.HAUTE, 999L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void assignerTechnicien_incidentOuvertSansTechnicien_metEnFormeEtPasseAssigne() {
        Incident ouvert = new Incident(
                1L, "Souris bloquée", Priorite.BASSE, Statut.OUVERT, 1L, LocalDateTime.now(), null
        );
        when(repository.findById(1L)).thenReturn(Optional.of(ouvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.assignerTechnicien(1L, "  aLiCe ");

        assertEquals("Alice", resultat.getTechnicienAssigne());
        assertEquals(Statut.ASSIGNE, resultat.getStatut());
        verify(repository).save(any(Incident.class));
    }
}