package ca.cegep.incidents.model;

import java.time.LocalDateTime;

import ca.cegep.incidents.common.enums.Statut;

/** Stores a single status change for an incident with a timestamp. */
public record ChangementStatut(
        Statut ancienStatut,
        Statut nouveauStatut,
        LocalDateTime dateChangement
) {}