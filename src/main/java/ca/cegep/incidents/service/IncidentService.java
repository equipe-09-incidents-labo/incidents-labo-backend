package ca.cegep.incidents.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(IncidentService.class);

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    public IncidentService(IncidentRepository repository, PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    public Incident creer(String description, Priorite priorite, Long posteId, String technicienAssigne) {
        validerChampsObligatoires(description, priorite, posteId);
        verifierPosteExiste(posteId);

        Incident incident = new Incident(
                null,
                description,
                priorite,
                Statut.OUVERT,
                posteId,
                LocalDateTime.now(),
                technicienAssigne);
        return repository.save(incident);
    }

    public Incident modifier(Long id, String description, Priorite priorite, Long posteId, String technicienAssigne) {
        Incident incident = trouver(id);
        validerChampsObligatoires(description, priorite, posteId);
        verifierPosteExiste(posteId);

        incident.setDescription(description);
        incident.setPriorite(priorite);
        incident.setPosteId(posteId);
        incident.setTechnicienAssigne(technicienAssigne);
        return repository.save(incident);
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    public Incident changerStatut(Long id, Statut nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut est obligatoire");
        }
        Incident incident = trouver(id);
        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Impossible de modifier le statut d'un incident déjà fermé");
        }
        Statut ancienStatut = incident.getStatut();
        incident.setStatut(nouveauStatut);
        incident.enregistrerChangementStatut(ancienStatut, nouveauStatut);
        return repository.save(incident);
    }

    public Incident assignerTechnicien(Long id, String technicien) {
        Incident incident = trouver(id);

        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Impossible d'assigner un technicien à un incident fermé");
        }
        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }
        Statut ancienStatut = incident.getStatut();
        incident.nettoieEtSetTechnicienAssigne(technicien);
        incident.transitionDeStatut();
        if (incident.getStatut() != ancienStatut) {
            incident.enregistrerChangementStatut(ancienStatut, incident.getStatut());
        }

        LOGGER.info("Technicien {} assigné à l'incident #{}", incident.getTechnicienAssigne(), incident.getId());

        return repository.save(incident);
    }

    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        if (heuresEcoulees <= 0) {
            return 0;
        }

        int delai = (int) (heuresEcoulees * priorite.getFacteurDelai());
        return Math.min(delai, priorite.getMaxDelai());
    }

    private void validerChampsObligatoires(String description, Priorite priorite, Long posteId) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (posteId == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
    }

    private void verifierPosteExiste(Long posteId) {
        posteRepository.findById(posteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Poste", posteId));
    }

    public List<ChangementStatut> listerHistoriqueStatuts(Long id) {
        return trouver(id).getHistoriqueStatuts();
    }
}