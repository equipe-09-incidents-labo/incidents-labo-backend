package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

@ExtendWith(MockitoExtension.class)
class PosteServiceTest {

    @Mock
    private PosteRepository repository;

    @Mock
    private LocalRepository localRepository;

    @InjectMocks
    private PosteService service;

    @Test
    void lister_retourneTousLesPostes() {
        // Arrange
        List<Poste> postes = List.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L));
        when(repository.findAll()).thenReturn(postes);

        // Act
        List<Poste> resultat = service.lister();

        // Assert
        assertEquals(postes, resultat);
    }

    @Test
    void listerParLocal_localExistant_retourneLesPostesDuLocal() {
        // Arrange
        List<Poste> postes = List.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L));
        when(localRepository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));
        when(repository.findByLocalId(1L)).thenReturn(postes);

        // Act
        List<Poste> resultat = service.listerParLocal(1L);

        // Assert
        assertEquals(postes, resultat);
    }

    @Test
    void listerParLocal_localInconnu_lanceExceptionSansChercherLesPostes() {
        // Arrange
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.listerParLocal(99L));

        // Assert
        verify(repository, never()).findByLocalId(any());
    }

    @Test
    void trouver_idInconnu_lanceRessourceIntrouvableException() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RessourceIntrouvableException ex = assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));

        // Assert
        assertEquals("Poste introuvable avec l'id 99", ex.getMessage());
    }

    @Test
    void trouver_idExistant_retourneLePoste() {
        // Arrange
        Poste poste = new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(poste));

        // Act
        Poste resultat = service.trouver(1L);

        // Assert
        assertSame(poste, resultat);
    }

    @Test
    void creer_donneesValides_sauvegardeLePoste() {
        // Arrange
        when(localRepository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));
        when(repository.save(any(Poste.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Poste resultat = service.creer("Poste 4", Etat.FONCTIONNEL, 1L);

        // Assert
        assertEquals("Poste 4", resultat.getNumero());
        assertEquals(Etat.FONCTIONNEL, resultat.getEtat());
        assertEquals(1L, resultat.getLocalId());
        verify(repository).save(any(Poste.class));
    }

    @Test
    void creer_numeroVide_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Arrange (nothing to set up)

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.creer(" ", Etat.FONCTIONNEL, 1L));
        assertThrows(IllegalArgumentException.class, () -> service.creer(null, Etat.FONCTIONNEL, 1L));

        // Assert
        verify(repository, never()).save(any());
    }

    @Test
    void creer_localInconnu_lanceExceptionSansSauvegarder() {
        // Arrange
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.creer("Poste 4", Etat.FONCTIONNEL, 99L));

        // Assert
        verify(repository, never()).save(any());
    }

    @Test
    void changerEtat_posteExistant_metAJourEtSauvegarde() {
        // Arrange
        Poste poste = new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(poste));
        when(repository.save(poste)).thenReturn(poste);

        // Act
        Poste resultat = service.changerEtat(1L, Etat.HORS_SERVICE);

        // Assert
        assertEquals(Etat.HORS_SERVICE, resultat.getEtat());
        verify(repository).save(poste);
    }

    @Test
    void supprimer_idExistant_appelleDeleteById() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L)));

        // Act
        service.supprimer(1L);

        // Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void supprimer_idInconnu_lanceExceptionSansSupprimer() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(99L));

        // Assert
        verify(repository, never()).deleteById(any());
    }
}