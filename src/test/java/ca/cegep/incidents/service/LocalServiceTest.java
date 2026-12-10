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

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.repository.LocalRepository;

@ExtendWith(MockitoExtension.class)
class LocalServiceTest {

    @Mock
    private LocalRepository repository;

    @InjectMocks
    private LocalService service;

    @Test
    void lister_retourneTousLesLocauxDuRepository() {
        // Arrange
        List<Local> locaux = List.of(new Local(1L, "S-021", "S"), new Local(2L, "S-028", "S"));
        when(repository.findAll()).thenReturn(locaux);

        // Act
        List<Local> resultat = service.lister();

        // Assert
        assertEquals(locaux, resultat);
    }

    @Test
    void trouver_idExistant_retourneLeLocal() {
        // Arrange
        Local local = new Local(1L, "S-021", "S");
        when(repository.findById(1L)).thenReturn(Optional.of(local));

        // Act
        Local resultat = service.trouver(1L);

        // Assert
        assertSame(local, resultat);
    }

    @Test
    void trouver_idInconnu_lanceRessourceIntrouvableException() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RessourceIntrouvableException ex =
                assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));

        // Assert
        assertEquals("Local introuvable avec l'id 99", ex.getMessage());
    }

    @Test
    void creer_donneesValides_sauvegardeEtRetourneLeLocal() {
        // Arrange
        when(repository.save(any(Local.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Local resultat = service.creer("S-030", "S");

        // Assert
        assertEquals("S-030", resultat.getNom());
        assertEquals("S", resultat.getBatiment());
        verify(repository).save(any(Local.class));
    }

    @Test
    void creer_nomVide_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.creer("  ", "S"));
        assertThrows(IllegalArgumentException.class, () -> service.creer(null, "S"));

        // Assert
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_donneesValides_metAJourLesChampsEtSauvegarde() {
        // Arrange
        Local existant = new Local(1L, "S-021", "S");
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        // Act
        Local resultat = service.modifier(1L, "S-021B", "R");

        // Assert
        assertEquals("S-021B", resultat.getNom());
        assertEquals("R", resultat.getBatiment());
        verify(repository).save(existant);
    }

    @Test
    void modifier_nomVide_lanceIllegalArgumentExceptionSansSauvegarder() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.modifier(1L, "", "S"));

        // Assert
        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_idExistant_appelleDeleteById() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(new Local(1L, "S-021", "S")));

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