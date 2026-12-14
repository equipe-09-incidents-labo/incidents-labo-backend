# Changelog

Toutes les modifications notables de `incidents-labo-backend` sont listées ici.
Ce projet suit le [versionnage sémantique (SemVer)](https://semver.org/lang/fr/).

## [1.1.0] - 2026-12-13

### Ajouté
- Filtrage et recherche des incidents (`GET /api/incidents`).
- Export CSV des incidents (`GET /api/incidents/export`).
- Historique horodaté des changements de statut (`GET /api/incidents/{id}/historique`).
- Statistiques par local (`GET /api/statistiques/locaux`).
- Chart Helm et manifestes Kubernetes dans `helm/incidents-labo/`.
- Mise à jour du `README.md` (badges CI/SonarCloud, bogues/smells, déploiement AKS).

## [1.0.0] - 2026-12-10

### Ajouté
- `Dockerfile` multi-stage Alpine et pipeline CI/CD GitHub Actions (tests, JaCoCo, SonarCloud, Trivy, GHCR, Release).
- Tests unitaires et contrôleurs avec vérification de couverture JaCoCo.

### Modifié
- Réusinage des code smells (énumérations `Priorite`/`Statut`/`Etat`, `Constants`, découpage de `assignerTechnicien` avec SLF4J).

### Corrigé
- Validation de `posteId` à la création et modification d'un incident.
- Immuabilité d'un incident `FERME` lors du changement de statut ou de l'assignation.
- Correction du `NullPointerException` à l'assignation et du cast par défaut dans `PosteController`.
