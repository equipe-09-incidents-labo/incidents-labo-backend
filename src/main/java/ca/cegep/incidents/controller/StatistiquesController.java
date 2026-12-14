package ca.cegep.incidents.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.service.StatistiquesService;

/** REST controller exposing incident statistics per lab room. */
@RestController
@RequestMapping("/api/statistiques")
public class StatistiquesController {

    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping("/locaux")
    public List<StatistiquesLocal> listerStatistiquesLocaux() {
        return service.calculerPourTousLesLocaux();
    }

    @GetMapping("/locaux/{localId}")
    public StatistiquesLocal trouverStatistiquesLocal(@PathVariable Long localId) {
        return service.calculerPourLocal(localId);
    }
}
