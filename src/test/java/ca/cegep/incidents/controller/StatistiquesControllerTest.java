package ca.cegep.incidents.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.service.StatistiquesService;

@ExtendWith(MockitoExtension.class)
class StatistiquesControllerTest {

    @Mock
    private StatistiquesService service;

    @InjectMocks
    private StatistiquesController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void listerStatistiquesLocaux_retourne200EtListe() throws Exception {
        // Arrange
        StatistiquesLocal stats = new StatistiquesLocal(1L, "S-021", "S", 3, 2, 4.0, "Poste 2");
        when(service.calculerPourTousLesLocaux()).thenReturn(List.of(stats));

        // Act + Assert
        mockMvc.perform(get("/api/statistiques/locaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nomLocal").value("S-021"))
                .andExpect(jsonPath("$[0].posteLePlusSignale").value("Poste 2"));
    }

    @Test
    void trouverStatistiquesLocal_idExistant_retourne200() throws Exception {
        // Arrange
        StatistiquesLocal stats = new StatistiquesLocal(1L, "S-021", "S", 3, 2, 4.0, "Poste 2");
        when(service.calculerPourLocal(1L)).thenReturn(stats);

        // Act + Assert
        mockMvc.perform(get("/api/statistiques/locaux/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentsOuverts").value(2))
                .andExpect(jsonPath("$.tempsMoyenResolutionHeures").value(4.0));
    }

    @Test
    void trouverStatistiquesLocal_idInconnu_retourne404() throws Exception {
        // Arrange
        when(service.calculerPourLocal(99L)).thenThrow(new RessourceIntrouvableException("Local", 99L));

        // Act + Assert
        mockMvc.perform(get("/api/statistiques/locaux/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Local introuvable avec l'id 99"));
    }
}
