package ca.cegep.incidents.common.enums;

import ca.cegep.incidents.common.Constants;

public enum Priorite {
    
    HAUTE(Constants.FACTEUR_DELAI_HAUTE, Constants.MAX_DELAI_HAUTE),  
    MOYENNE(Constants.FACTEUR_DELAI_MOYEN, Constants.MAX_DELAI_MOYEN),
    BASSE(Constants.FACTEUR_DELAI_BASSE, Constants.MAX_DELAI_BASSE);  

    private final double facteurDelai;
    private final int maxDelai;

    Priorite(double facteurDelai, int maxDelai) {
        this.facteurDelai = facteurDelai;
        this.maxDelai = maxDelai;
    }

    public double getFacteurDelai() {
        return this.facteurDelai;
    }

    public int getMaxDelai() {
        return this.maxDelai;
    }
}
