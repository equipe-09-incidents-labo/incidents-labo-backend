package ca.cegep.incidents.model;

/** Holds incident statistics computed for a single lab room. */
public record StatistiquesLocal(
        Long localId,
        String nomLocal,
        String batiment,
        long totalIncidents,
        long incidentsOuverts,
        double tempsMoyenResolutionHeures,
        String posteLePlusSignale
) {
}
