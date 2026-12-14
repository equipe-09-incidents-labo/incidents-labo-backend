package ca.cegep.incidents.service;

import java.time.Duration;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

/** Computes incident statistics per lab room. */
@Service
public class StatistiquesService {

    private final LocalRepository localRepository;
    private final PosteRepository posteRepository;
    private final IncidentRepository incidentRepository;

    public StatistiquesService(
            LocalRepository localRepository,
            PosteRepository posteRepository,
            IncidentRepository incidentRepository) {
        this.localRepository = localRepository;
        this.posteRepository = posteRepository;
        this.incidentRepository = incidentRepository;
    }

    public List<StatistiquesLocal> calculerPourTousLesLocaux() {
        return localRepository.findAll().stream()
                .map(this::calculerPourLocal)
                .toList();
    }

    public StatistiquesLocal calculerPourLocal(Long localId) {
        Local local = localRepository.findById(localId)
                .orElseThrow(() -> new RessourceIntrouvableException("Local", localId));
        return calculerPourLocal(local);
    }

    private StatistiquesLocal calculerPourLocal(Local local) {
        List<Poste> postes = posteRepository.findByLocalId(local.getId());
        Map<Long, String> numeroParPosteId = new HashMap<>();
        for (Poste poste : postes) {
            numeroParPosteId.put(poste.getId(), poste.getNumero());
        }
        Set<Long> posteIds = numeroParPosteId.keySet();

        List<Incident> incidentsDuLocal = incidentRepository.findAll().stream()
                .filter(i -> posteIds.contains(i.getPosteId()))
                .toList();

        long totalIncidents = incidentsDuLocal.size();
        long incidentsOuverts = incidentsDuLocal.stream()
                .filter(i -> i.getStatut() != Statut.RESOLU && i.getStatut() != Statut.FERME)
                .count();

        double tempsMoyenHeures = calculerTempsMoyenResolutionHeures(incidentsDuLocal);
        String posteLePlusSignale = trouverPosteLePlusSignale(incidentsDuLocal, numeroParPosteId);

        return new StatistiquesLocal(
                local.getId(),
                local.getNom(),
                local.getBatiment(),
                totalIncidents,
                incidentsOuverts,
                tempsMoyenHeures,
                posteLePlusSignale
        );
    }

    private double calculerTempsMoyenResolutionHeures(List<Incident> incidents) {
        List<Incident> resolus = incidents.stream()
                .filter(i -> i.getDateSignalement() != null && i.getDateResolution() != null)
                .toList();

        if (resolus.isEmpty()) {
            return 0.0;
        }

        double totalHeures = 0.0;
        for (Incident incident : resolus) {
            long minutes = Duration.between(
                    incident.getDateSignalement().atZone(ZoneOffset.UTC),
                    incident.getDateResolution().atZone(ZoneOffset.UTC)).toMinutes();
            totalHeures += Math.max(0L, minutes) / 60.0;
        }

        double moyenne = totalHeures / resolus.size();
        return Math.round(moyenne * 100.0) / 100.0;
    }

    private String trouverPosteLePlusSignale(List<Incident> incidents, Map<Long, String> numeroParPosteId) {
        if (incidents.isEmpty()) {
            return "Aucun";
        }

        Map<Long, Long> comptesParPoste = incidents.stream()
                .collect(Collectors.groupingBy(Incident::getPosteId, Collectors.counting()));

        Long meilleurPosteId = null;
        long maxIncidents = -1;
        for (Map.Entry<Long, Long> entry : comptesParPoste.entrySet()) {
            if (entry.getValue() > maxIncidents) {
                maxIncidents = entry.getValue();
                meilleurPosteId = entry.getKey();
            }
        }

        return numeroParPosteId.getOrDefault(meilleurPosteId, "Aucun");
    }
}
