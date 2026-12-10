package ca.cegep.incidents.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;

@ExtendWith(MockitoExtension.class)
class PosteControllerTest {

        @Mock
        private PosteService service;

        @InjectMocks
        private PosteController controller;

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
                mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GestionnaireErreurs()).build();
        }

        @Test
        void lister_sansFiltre_retourneTousLesPostes() throws Exception {
                // Arrange
                when(service.lister()).thenReturn(List.of(
                        new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L),
                        new Poste(2L, "Poste 1", Etat.HORS_SERVICE, 2L)
                ));

                // Act
                ResultActions resultat = mockMvc.perform(get("/api/postes"));

                // Assert
                resultat.andExpect(status().isOk())
                        .andExpect(jsonPath("$.length()").value(2));
                
                verify(service, never()).listerParLocal(1L);
        }

        @Test
        void lister_avecLocalId_retourneLesPostesDuLocal() throws Exception {
                // Arrange
                when(service.listerParLocal(1L)).thenReturn(List.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L)));

                // Act
                ResultActions resultat = mockMvc.perform(get("/api/postes").param("localId", "1"));

                // Assert
                resultat.andExpect(status().isOk())
                        .andExpect(jsonPath("$.length()").value(1))
                        .andExpect(jsonPath("$[0].localId").value(1));
        }

        @Test
        void lister_localIdInconnu_retourne404() throws Exception {
                // Arrange
                when(service.listerParLocal(99L)).thenThrow(new RessourceIntrouvableException("Local", 99L));

                // Act
                ResultActions resultat = mockMvc.perform(get("/api/postes").param("localId", "99"));

                // Assert
                resultat.andExpect(status().isNotFound())
                        .andExpect(jsonPath("$.erreur").value("Local introuvable avec l'id 99"));
        }

        @Test
        void trouver_idInconnu_retourne404() throws Exception {
                // Arrange
                when(service.trouver(99L)).thenThrow(new RessourceIntrouvableException("Poste", 99L));

                // Act
                ResultActions resultat = mockMvc.perform(get("/api/postes/99"));

                // Assert
                resultat.andExpect(status().isNotFound())
                        .andExpect(jsonPath("$.erreur").value("Poste introuvable avec l'id 99"));
        }

        @Test
        void creer_corpsValide_retourne201() throws Exception {
                // Arrange
                when(service.creer("Poste 4", Etat.HORS_SERVICE, 1L))
                        .thenReturn(new Poste(7L, "Poste 4", Etat.HORS_SERVICE, 1L));

                // Act
                ResultActions resultat = mockMvc.perform(post("/api/postes")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"numero\":\"Poste 4\",\"etat\":\"HORS_SERVICE\",\"localId\":1}"));

                // Assert
                resultat.andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").value(7))
                        .andExpect(jsonPath("$.etat").value("HORS_SERVICE"));
        }

        @Test
        void creer_numeroInvalide_retourne400() throws Exception {
                // Arrange
                when(service.creer("", Etat.FONCTIONNEL, 1L))
                        .thenThrow(new IllegalArgumentException("Le numéro du poste est obligatoire"));

                // Act
                ResultActions resultat = mockMvc.perform(post("/api/postes")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"numero\":\"\",\"etat\":\"FONCTIONNEL\",\"localId\":1}"));

                // Assert
                resultat.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.erreur").value("Le numéro du poste est obligatoire"));
        }

        @Test
        void changerEtat_corpsValide_retourne200() throws Exception {
                // Arrange
                when(service.changerEtat(1L, Etat.HORS_SERVICE))
                        .thenReturn(new Poste(1L, "Poste 1", Etat.HORS_SERVICE, 1L));

                // Act
                ResultActions resultat = mockMvc.perform(
                        patch("/api/postes/1/etat")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"etat\":\"HORS_SERVICE\"}")
                        );

                // Assert
                resultat.andExpect(status().isOk())
                        .andExpect(jsonPath("$.etat").value("HORS_SERVICE"));
        }

        @Test
        void supprimer_idExistant_retourne204() throws Exception {
                // Act
                ResultActions resultat = mockMvc.perform(delete("/api/postes/1"));

                // Assert
                resultat.andExpect(status().isNoContent());
                
                verify(service).supprimer(1L);
        }
}