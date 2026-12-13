package ca.cegep.incidents.service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.model.FiltreIncidents;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

/** Génère l'export CSV des incidents (mêmes critères de filtrage que la liste). */
@Service
public class IncidentExportService {

    private static final String BOM_UTF8 = "\uFEFF"; // permet à Excel d'afficher correctement les accents
    private static final String SEPARATEUR = ",";
    private static final String FIN_DE_LIGNE = "\r\n";
    private static final String EN_TETE = String.join(SEPARATEUR,
            "ID", "Description", "Priorité", "Statut", "Local", "Poste", "Date de signalement", "Technicien assigné");
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Un tableur interprète une cellule commençant par l'un de ces caractères comme une formule. */
    private static final String DEBUTS_DE_FORMULE = "=+-@\t\r";

    private final IncidentService incidentService;
    private final PosteRepository posteRepository;
    private final LocalRepository localRepository;

    public IncidentExportService(IncidentService incidentService, PosteRepository posteRepository,
            LocalRepository localRepository) {
        this.incidentService = incidentService;
        this.posteRepository = posteRepository;
        this.localRepository = localRepository;
    }

    public String exporterCsv(FiltreIncidents filtre) {
        List<Incident> incidents = incidentService.lister(filtre);
        Map<Long, Poste> postes = posteRepository.findAll().stream()
                .collect(Collectors.toMap(Poste::getId, Function.identity()));
        Map<Long, Local> locaux = localRepository.findAll().stream()
                .collect(Collectors.toMap(Local::getId, Function.identity()));

        StringBuilder csv = new StringBuilder(BOM_UTF8).append(EN_TETE).append(FIN_DE_LIGNE);
        for (Incident incident : incidents) {
            csv.append(ligne(incident, postes, locaux)).append(FIN_DE_LIGNE);
        }
        return csv.toString();
    }

    private String ligne(Incident incident, Map<Long, Poste> postes, Map<Long, Local> locaux) {
        Poste poste = postes.get(incident.getPosteId());
        Local local = poste == null ? null : locaux.get(poste.getLocalId());

        return List.of(
                Objects.toString(incident.getId(), ""),
                Objects.toString(incident.getDescription(), ""),
                Objects.toString(incident.getPriorite(), ""),
                Objects.toString(incident.getStatut(), ""),
                local == null ? "" : local.getNom(),
                poste == null ? "" : poste.getNumero(),
                incident.getDateSignalement() == null ? "" : FORMAT_DATE.format(incident.getDateSignalement()),
                Objects.toString(incident.getTechnicienAssigne(), ""))
                .stream()
                .map(this::echapper)
                .collect(Collectors.joining(SEPARATEUR));
    }

    /** Neutralise les formules, puis met la valeur entre guillemets si elle contient un caractère spécial CSV. */
    private String echapper(String valeur) {
        if (valeur.isEmpty()) {
            return valeur;
        }
        String neutralisee = DEBUTS_DE_FORMULE.indexOf(valeur.charAt(0)) >= 0 ? "'" + valeur : valeur;
        boolean aProteger = neutralisee.contains(SEPARATEUR) || neutralisee.contains("\"")
                || neutralisee.contains("\n") || neutralisee.contains("\r");
        return aProteger ? "\"" + neutralisee.replace("\"", "\"\"") + "\"" : neutralisee;
    }
}