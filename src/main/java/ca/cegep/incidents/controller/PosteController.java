package ca.cegep.incidents.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ca.cegep.incidents.common.enums.Etat;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.service.PosteService;

/** CONTRÔLEUR REST : gestion des postes informatiques. */
@RestController
@RequestMapping("/api/postes")
public class PosteController {

    private final PosteService service;

    public PosteController(PosteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Poste> lister(@RequestParam(required = false) Long localId) {
        if (localId != null) {
            return service.listerParLocal(localId);
        }
        return service.lister();
    }

    @GetMapping("/{id}")
    public Poste trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Poste creer(@RequestBody Map<String, Object> corps) {
        String numero = (String) corps.get("numero");
        Etat etat = Etat.valueOf((String) corps.getOrDefault("etat", Etat.FONCTIONNEL.name().toString()));
        Long localId = Long.valueOf(corps.get("localId").toString());
        return service.creer(numero, etat, localId);
    }

    @PatchMapping("/{id}/etat")
    public Poste changerEtat(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        return service.changerEtat(id, Etat.valueOf((String) corps.get("etat")));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
