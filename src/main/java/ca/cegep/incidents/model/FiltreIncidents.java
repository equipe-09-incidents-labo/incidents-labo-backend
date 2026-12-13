package ca.cegep.incidents.model;

import java.time.LocalDate;

import ca.cegep.incidents.common.enums.Priorite;
import ca.cegep.incidents.common.enums.Statut;

public record FiltreIncidents(
        String recherche,
        Long localId,
        Priorite priorite,
        Statut statut,
        LocalDate dateDebut,
        LocalDate dateFin
) {
    public static FiltreIncidents aucun() {
        return new FiltreIncidents(null, null, null, null, null, null);
    }
}
