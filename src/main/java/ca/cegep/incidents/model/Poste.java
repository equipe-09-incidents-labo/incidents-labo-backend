package ca.cegep.incidents.model;

import ca.cegep.incidents.common.enums.Etat;

/** MODÈLE : un poste informatique (ordinateur) situé dans un {@link Local}. */
public class Poste {

    private Long id;
    private String numero;
    private Etat etat; // FONCTIONNEL ou HORS_SERVICE
    private Long localId;

    public Poste() {
    }

    public Poste(Long id, String numero, Etat etat, Long localId) {
        this.id = id;
        this.numero = numero;
        this.etat = etat;
        this.localId = localId;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return this.numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Etat getEtat() {
        return this.etat;
    }

    public void setEtat(Etat etat) {
        this.etat = etat;
    }

    public Long getLocalId() {
        return this.localId;
    }

    public void setLocalId(Long localId) {
        this.localId = localId;
    }
}
