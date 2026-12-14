package ca.cegep.incidents.model;

import java.time.LocalDateTime;

import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;

import java.util.ArrayList;
import java.util.List;

/**
 * MODÈLE : un incident signalé par un étudiant sur un {@link Poste} d'un local.
 * 
 * DONE
 * Code smell volontaire (semaine 6) : Primitive Obsession — {@code priorite} et
 * {@code statut}
 * sont représentés par de simples {@code String} partout dans le code (modèle,
 * service,
 * contrôleur) plutôt que par des enums, ce qui autorise des valeurs invalides
 * et disperse la
 * logique de validation/transition. À réusiner avec des enums (ex.
 * {@code Priorite}, {@code Statut}).
 */
public class Incident {

    private Long id;
    private String description;
    private Priorite priorite; // BASSE, MOYENNE ou HAUTE - DONE
    private Statut statut; // OUVERT, ASSIGNE, EN_COURS, RESOLU ou FERME - DONE
    private Long posteId;
    private LocalDateTime dateSignalement;
    private LocalDateTime dateResolution;
    private String technicienAssigne;
    private List<ChangementStatut> historiqueStatuts = new ArrayList<>();

    public Incident() {
    }

    public Incident(Long id, String description, Priorite priorite, Statut statut, Long posteId,
            LocalDateTime dateSignalement, String technicienAssigne) {
        this.id = id;
        this.description = description;
        this.priorite = priorite;
        this.statut = statut;
        this.posteId = posteId;
        this.dateSignalement = dateSignalement;
        this.technicienAssigne = technicienAssigne;
        if (statut != null) {
            LocalDateTime date = dateSignalement != null ? dateSignalement : LocalDateTime.now();
            this.historiqueStatuts.add(new ChangementStatut(null, statut, date));
        }
    }

    // Setters & Getters

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priorite getPriorite() {
        return this.priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Statut getStatut() {
        return this.statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Long getPosteId() {
        return this.posteId;
    }

    public void setPosteId(Long posteId) {
        this.posteId = posteId;
    }

    public LocalDateTime getDateSignalement() {
        return this.dateSignalement;
    }

    public void setDateSignalement(LocalDateTime dateSignalement) {
        this.dateSignalement = dateSignalement;
    }

    public LocalDateTime getDateResolution() {
        return this.dateResolution;
    }

    public void setDateResolution(LocalDateTime dateResolution) {
        this.dateResolution = dateResolution;
    }

    public String getTechnicienAssigne() {
        return this.technicienAssigne;
    }

    public void setTechnicienAssigne(String technicienAssigne) {
        this.technicienAssigne = technicienAssigne;
    }

    // other

    public void transitionDeStatut() {
        if (this.getStatut().equals(Statut.OUVERT)) {
            this.setStatut(Statut.ASSIGNE);
        } else if (this.getStatut().equals(Statut.ASSIGNE)) {
            this.setStatut(Statut.ASSIGNE);
        } else if (this.getStatut().equals(Statut.EN_COURS)) {
            this.setStatut(Statut.EN_COURS);
        } else {
            this.setStatut(Statut.ASSIGNE);
        }
    }

    public void nettoieEtSetTechnicienAssigne(String nomTechnicien) {
        String nomNettoye = nomTechnicien.trim();
        StringBuilder nomMisEnForme = new StringBuilder();

        for (int i = 0; i < nomNettoye.length(); i++) {
            char caractere = nomNettoye.charAt(i);
            if (i == 0) {
                nomMisEnForme.append(Character.toUpperCase(caractere));
            } else {
                nomMisEnForme.append(Character.toLowerCase(caractere));
            }
        }

        this.setTechnicienAssigne(nomMisEnForme.toString());
    }

    public List<ChangementStatut> getHistoriqueStatuts() {
        return this.historiqueStatuts;
    }

    public void enregistrerChangementStatut(Statut ancienStatut, Statut nouveauStatut) {
        this.historiqueStatuts.add(new ChangementStatut(ancienStatut, nouveauStatut, LocalDateTime.now()));
    }
}
