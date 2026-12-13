package ca.cegep.incidents.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.model.FiltreIncidents;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

@ExtendWith(MockitoExtension.class)
class IncidentExportServiceTest {

    private static final String BOM = "\uFEFF";
    private static final String EN_TETE =
            "ID,Description,Priorité,Statut,Local,Poste,Date de signalement,Technicien assigné";
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 6, 15, 12, 30, 5);

    @Mock
    private IncidentService incidentService;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private LocalRepository localRepository;

    private IncidentExportService service;

    @BeforeEach
    void setUp() {
        service = new IncidentExportService(incidentService, posteRepository, localRepository);
    }

    private void donneesDeReference() {
        when(posteRepository.findAll()).thenReturn(List.of(new Poste(1L, "Poste 1", Etat.FONCTIONNEL, 1L)));
        when(localRepository.findAll()).thenReturn(List.of(new Local(1L, "S-021", "S")));
    }

    private Incident incident(String description, Long posteId, String technicien) {
        return new Incident(7L, description, Priorite.HAUTE, Statut.EN_COURS, posteId, DATE, technicien);
    }

    private String[] lignes(String csv) {
        return csv.split("\r\n");
    }

    @Test
    void exporterCsv_commenceParUnBomEtLEnTete() {
        when(incidentService.lister(FiltreIncidents.aucun())).thenReturn(List.of());

        String csv = service.exporterCsv(FiltreIncidents.aucun());

        assertEquals(BOM + EN_TETE + "\r\n", csv);
    }

    @Test
    void exporterCsv_incidentComplet_produitLaLigneAttendue() {
        donneesDeReference();
        when(incidentService.lister(FiltreIncidents.aucun())).thenReturn(List.of(incident("Écran noir", 1L, "Alice")));

        String[] lignes = lignes(service.exporterCsv(FiltreIncidents.aucun()));

        assertEquals(2, lignes.length);
        assertEquals("7,Écran noir,HAUTE,EN_COURS,S-021,Poste 1,2026-06-15 12:30:05,Alice", lignes[1]);
    }

    @Test
    void exporterCsv_posteInconnuEtSansTechnicien_laisseLesCellulesVides() {
        donneesDeReference();
        when(incidentService.lister(FiltreIncidents.aucun())).thenReturn(List.of(incident("Écran noir", 99L, null)));

        String[] lignes = lignes(service.exporterCsv(FiltreIncidents.aucun()));

        assertEquals("7,Écran noir,HAUTE,EN_COURS,,,2026-06-15 12:30:05,", lignes[1]);
    }

    @Test
    void exporterCsv_descriptionAvecVirguleEtGuillemets_estProtegee() {
        donneesDeReference();
        when(incidentService.lister(FiltreIncidents.aucun()))
                .thenReturn(List.of(incident("Écran \"noir\", clignote", 1L, null)));

        String[] lignes = lignes(service.exporterCsv(FiltreIncidents.aucun()));

        assertTrue(lignes[1].startsWith("7,\"Écran \"\"noir\"\", clignote\",HAUTE"));
    }

    @Test
    void exporterCsv_descriptionSurPlusieursLignes_resteDansUneSeuleCellule() {
        donneesDeReference();
        when(incidentService.lister(FiltreIncidents.aucun()))
                .thenReturn(List.of(incident("Ligne 1\nLigne 2", 1L, null)));

        String[] lignes = lignes(service.exporterCsv(FiltreIncidents.aucun()));

        assertEquals(2, lignes.length);
        assertTrue(lignes[1].startsWith("7,\"Ligne 1\nLigne 2\",HAUTE"));
    }

    @Test
    void exporterCsv_descriptionDebutantParCaractereDeFormule_estNeutralisee() {
        donneesDeReference();
        when(incidentService.lister(FiltreIncidents.aucun())).thenReturn(List.of(
                incident("=SUM(A1:A9)", 1L, null),
                incident("+cmd", 1L, null),
                incident("-1+1", 1L, null),
                incident("@risque", 1L, null)));

        String[] lignes = lignes(service.exporterCsv(FiltreIncidents.aucun()));

        assertTrue(lignes[1].startsWith("7,'=SUM(A1:A9),HAUTE"));
        assertTrue(lignes[2].startsWith("7,'+cmd,HAUTE"));
        assertTrue(lignes[3].startsWith("7,'-1+1,HAUTE"));
        assertTrue(lignes[4].startsWith("7,'@risque,HAUTE"));
    }

    @Test
    void exporterCsv_transmetLeFiltreAuService() {
        FiltreIncidents filtre = new FiltreIncidents("écran", 1L, Priorite.HAUTE, Statut.OUVERT,
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        when(incidentService.lister(filtre)).thenReturn(List.of());

        service.exporterCsv(filtre);

        verify(incidentService).lister(filtre);
    }
}
