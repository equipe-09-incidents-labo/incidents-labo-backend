package ca.cegep.incidents.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.FiltreIncidents;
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

    @Test
    void changerStatut_versResolu_enregistreDateResolution() {
        Incident ouvert = new Incident(
                1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), "Alice"
        );
        when(repository.findById(1L)).thenReturn(Optional.of(ouvert));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident resultat = service.changerStatut(1L, Statut.RESOLU);

        assertEquals(Statut.RESOLU, resultat.getStatut());
        assertNotNull(resultat.getDateResolution());
    }

    // ---------- lister(FiltreIncidents) ----------

    private static final LocalDateTime MIDI_15_JUIN = LocalDateTime.of(2026, 6, 15, 12, 0);

    private List<Incident> jeuDeDonnees() {
        return List.of(
                new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, MIDI_15_JUIN.minusDays(10), null),
                new Incident(2L, "Clavier cassé", Priorite.BASSE, Statut.RESOLU, 2L, MIDI_15_JUIN, "Alice"),
                new Incident(3L, "Souris morte", Priorite.HAUTE, Statut.RESOLU, 3L, MIDI_15_JUIN.plusDays(10), "Bob"));
    }

    private List<Long> ids(List<Incident> incidents) {
        return incidents.stream().map(Incident::getId).toList();
    }

    @Test
    void lister_sansFiltre_retourneTousLesIncidents() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());

        assertEquals(List.of(1L, 2L, 3L), ids(service.lister(FiltreIncidents.aucun())));
    }

    @Test
    void lister_parRecherche_ignoreLaCasseEtLesEspaces() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents("  CLAVIER ", null, null, null, null, null);

        assertEquals(List.of(2L), ids(service.lister(filtre)));
    }

    @Test
    void lister_rechercheVide_neFiltrePas() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents("   ", null, null, null, null, null);

        assertEquals(3, service.lister(filtre).size());
    }

    @Test
    void lister_parPriorite_garde_seulementLaPrioriteDemandee() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents(null, null, Priorite.HAUTE, null, null, null);

        assertEquals(List.of(1L, 3L), ids(service.lister(filtre)));
    }

    @Test
    void lister_parStatut_garde_seulementLeStatutDemande() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, Statut.RESOLU, null, null);

        assertEquals(List.of(2L, 3L), ids(service.lister(filtre)));
    }

    @Test
    void lister_parLocal_garde_seulementLesIncidentsDesPostesDuLocal() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        when(posteRepository.findByLocalId(1L)).thenReturn(List.of(
                new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L),
                new Poste(3L, "Poste 3", Etat.FONCTIONNEL, 1L)));
        FiltreIncidents filtre = new FiltreIncidents(null, 1L, null, null, null, null);

        assertEquals(List.of(1L, 3L), ids(service.lister(filtre)));
    }

    @Test
    void lister_localSansPoste_retourneUneListeVide() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        when(posteRepository.findByLocalId(99L)).thenReturn(List.of());
        FiltreIncidents filtre = new FiltreIncidents(null, 99L, null, null, null, null);

        assertTrue(service.lister(filtre).isEmpty());
    }

    @Test
    void lister_dateDebut_estInclusive() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, null, LocalDate.of(2026, 6, 15), null);

        assertEquals(List.of(2L, 3L), ids(service.lister(filtre)));
    }

    @Test
    void lister_dateFin_couvreTouteLaJourneeIndiquee() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, null, null, LocalDate.of(2026, 6, 15));

        assertEquals(List.of(1L, 2L), ids(service.lister(filtre)));
    }

    @Test
    void lister_plageDeDates_garde_seulementLesIncidentsDansLaPlage() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        LocalDate jour = LocalDate.of(2026, 6, 15);
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, null, jour, jour);

        assertEquals(List.of(2L), ids(service.lister(filtre)));
    }

    @Test
    void lister_incidentSansDate_estExclusQuandUnFiltreDeDateEstActif() {
        Incident sansDate = new Incident(4L, "Sans date", Priorite.BASSE, Statut.OUVERT, 1L, null, null);
        when(repository.findAll()).thenReturn(List.of(sansDate));
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, null, LocalDate.of(2026, 1, 1), null);

        assertTrue(service.lister(filtre).isEmpty());
    }

    @Test
    void lister_filtresCombines_appliqueTousLesCriteres() {
        when(repository.findAll()).thenReturn(jeuDeDonnees());
        FiltreIncidents filtre = new FiltreIncidents("souris", null, Priorite.HAUTE, Statut.RESOLU,
                LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 30));

        assertEquals(List.of(3L), ids(service.lister(filtre)));
    }

    @Test
    void lister_dateDebutApresDateFin_lanceIllegalArgumentException() {
        FiltreIncidents filtre = new FiltreIncidents(null, null, null, null,
                LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 10));

        assertThrows(IllegalArgumentException.class, () -> service.lister(filtre));
        verify(repository, never()).findAll();
    }
}