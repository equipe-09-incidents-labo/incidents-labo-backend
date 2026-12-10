package ca.cegep.incidents.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.service.LocalService;

@ExtendWith(MockitoExtension.class)
class LocalControllerTest {

    @Mock
    private LocalService service;

    @InjectMocks
    private LocalController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GestionnaireErreurs()).build();
    }

    @Test
    void lister_retourne200EtLaListeDesLocaux() throws Exception {
        // Arrange
        when(service.lister()).thenReturn(List.of(new Local(1L, "S-021", "S"), new Local(2L, "S-028", "S")));

        // Act
        ResultActions resultat = mockMvc.perform(get("/api/locaux"));

        // Assert
        resultat.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("S-021"));
    }

    @Test
    void trouver_idExistant_retourne200() throws Exception {
        // Arrange
        when(service.trouver(1L)).thenReturn(new Local(1L, "S-021", "S"));

        // Act
        ResultActions resultat = mockMvc.perform(get("/api/locaux/1"));

        // Assert
        resultat.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.batiment").value("S"));
    }

    @Test
    void trouver_idInconnu_retourne404AvecMessageDErreur() throws Exception {
        // Arrange
        when(service.trouver(99L)).thenThrow(new RessourceIntrouvableException("Local", 99L));

        // Act
        ResultActions resultat = mockMvc.perform(get("/api/locaux/99"));

        // Assert
        resultat.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Local introuvable avec l'id 99"));
    }

    @Test
    void creer_corpsValide_retourne201() throws Exception {
        // Arrange
        when(service.creer("S-030", "S")).thenReturn(new Local(6L, "S-030", "S"));

        // Act
        ResultActions resultat = mockMvc.perform(
            post("/api/locaux")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"S-030\",\"batiment\":\"S\"}")
            );

        // Assert
        resultat.andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.nom").value("S-030"));
    }

    @Test
    void creer_nomInvalide_retourne400() throws Exception {
        // Arrange
        when(service.creer("", "S")).thenThrow(new IllegalArgumentException("Le nom du local est obligatoire"));

        // Act
        ResultActions resultat = mockMvc.perform(
            post("/api/locaux")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"\",\"batiment\":\"S\"}")
            );

        // Assert
        resultat.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Le nom du local est obligatoire"));
    }

    @Test
    void modifier_corpsValide_retourne200() throws Exception {
        // Arrange
        when(service.modifier(1L, "S-021B", "R")).thenReturn(new Local(1L, "S-021B", "R"));

        // Act
        ResultActions resultat = mockMvc.perform(put("/api/locaux/1")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("{\"nom\":\"S-021B\",\"batiment\":\"R\"}"));

        // Assert
        resultat.andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("S-021B"));
    }

    @Test
    void supprimer_idExistant_retourne204() throws Exception {
        // Act
        ResultActions resultat = mockMvc.perform(delete("/api/locaux/1"));

        // Assert
        resultat.andExpect(status().isNoContent());

        verify(service).supprimer(1L);
    }
}