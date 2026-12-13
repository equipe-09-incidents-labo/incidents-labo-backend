package ca.cegep.incidents.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.FiltreIncidents;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService service;

    @InjectMocks
    private IncidentController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GestionnaireErreurs()).build();
    }

    @Test
    void lister_sansParametre_transmetUnFiltreVide() throws Exception {
        when(service.lister(any(FiltreIncidents.class))).thenReturn(List.of(
                new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null)));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(service).lister(FiltreIncidents.aucun());
    }

    @Test
    void lister_avecTousLesParametres_construitLeFiltreAttendu() throws Exception {
        when(service.lister(any(FiltreIncidents.class))).thenReturn(List.of());

        mockMvc.perform(get("/api/incidents")
                        .param("recherche", "écran")
                        .param("localId", "2")
                        .param("priorite", "HAUTE")
                        .param("statut", "EN_COURS")
                        .param("dateDebut", "2026-06-01")
                        .param("dateFin", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        ArgumentCaptor<FiltreIncidents> capteur = ArgumentCaptor.forClass(FiltreIncidents.class);
        verify(service).lister(capteur.capture());
        assertEquals(
                new FiltreIncidents("écran", 2L, Priorite.HAUTE, Statut.EN_COURS,
                        LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30)),
                capteur.getValue());
    }

    @Test
    void lister_prioriteInvalide_retourne400() throws Exception {
        mockMvc.perform(get("/api/incidents").param("priorite", "URGENTE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lister_dateInvalide_retourne400() throws Exception {
        mockMvc.perform(get("/api/incidents").param("dateDebut", "15-06-2026"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lister_plageDeDatesInversee_retourne400AvecLeMessageDuService() throws Exception {
        when(service.lister(any(FiltreIncidents.class)))
                .thenThrow(new IllegalArgumentException("La date de début doit précéder la date de fin"));

        mockMvc.perform(get("/api/incidents")
                        .param("dateDebut", "2026-06-20")
                        .param("dateFin", "2026-06-10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("La date de début doit précéder la date de fin"));
    }

    @Test
    void listerHistorique_retourneLHistoriqueDuService() {
        // Arrange: mock one status history entry
        ChangementStatut entree = new ChangementStatut(null, Statut.OUVERT, LocalDateTime.now());
        when(service.listerHistoriqueStatuts(1L)).thenReturn(List.of(entree));

        // Act: call controller method directly
        List<ChangementStatut> resultat = controller.listerHistorique(1L);

        // Assert: controller returns the list from the service
        assertEquals(1, resultat.size());
    }
}