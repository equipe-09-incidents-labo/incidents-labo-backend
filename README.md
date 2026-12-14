# incidents-labo-api — Backend

![Backend CI](https://github.com/equipe-09-incidents-labo/incidents-labo-backend/actions/workflows/ci.yml/badge.svg)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=equipe-09-incidents-labo_incidents-labo-backend&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=equipe-09-incidents-labo_incidents-labo-backend)

API REST Spring Boot (Java 25 / Maven) de signalement et de suivi des incidents sur les postes informatiques des laboratoires.

## Démarrer en local

```bash
./mvnw spring-boot:run
```

L'API démarre sur `http://localhost:8080`. La documentation interactive Swagger est disponible sur `http://localhost:8080/swagger-ui.html`.

## Lancer les tests et la couverture JaCoCo

```bash
./mvnw clean verify
```

Le rapport de couverture JaCoCo est généré dans `target/site/jacoco/index.html` (seuils configurés au niveau `BUNDLE` : 55 % lignes, 45 % branches).

## Architecture (packages)

| Package | Rôle |
|---|---|
| `common` / `common.enums` | Constantes (`Constants`) et énumérations typées (`Priorite`, `Statut`, `Etat`) |
| `model` | Entités et records du domaine (`Local`, `Poste`, `Incident`, `ChangementStatut`, `FiltreIncidents`, `StatistiquesLocal`) |
| `repository` | Stockage en mémoire (`LinkedHashMap`) avec données d'exemple préchargées |
| `service` | Logique métier, validation, filtrage, export CSV et calcul de statistiques |
| `controller` | Points d'entrée REST (`@RestController`) |
| `exception` | Exceptions métier et gestion centralisée des erreurs HTTP (`@RestControllerAdvice`) |

## Points d'entrée (endpoints) principaux

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/locaux` | Liste des locaux |
| GET | `/api/locaux/{id}` | Détail d'un local |
| POST / PUT / DELETE | `/api/locaux` / `/api/locaux/{id}` | Créer, modifier ou supprimer un local |
| GET | `/api/postes?localId=` | Liste des postes (filtre optionnel par local) |
| GET / POST / DELETE | `/api/postes` / `/api/postes/{id}` | Consulter, créer ou supprimer un poste |
| PATCH | `/api/postes/{id}/etat` | Changer l'état d'un poste |
| GET | `/api/incidents` | Liste des incidents avec filtrage (`recherche`, `localId`, `priorite`, `statut`, `dateDebut`, `dateFin`) |
| GET | `/api/incidents/export` | Export CSV des incidents filtrés (`incidents.csv`) |
| GET | `/api/incidents/{id}` | Détail d'un incident |
| GET | `/api/incidents/{id}/historique` | Historique horodaté des changements de statut d'un incident |
| POST / PUT / DELETE | `/api/incidents` / `/api/incidents/{id}` | Signaler, modifier ou supprimer un incident |
| PATCH | `/api/incidents/{id}/statut` | Changer le statut d'un incident |
| PATCH | `/api/incidents/{id}/assigner` | Assigner un technicien |
| GET | `/api/statistiques/locaux` | Statistiques pour tous les locaux |
| GET | `/api/statistiques/locaux/{localId}` | Statistiques d'un local précis |

## Bogues corrigés

- **Validation de `posteId`** : `IncidentService.creer` et `modifier` vérifient désormais l'existence du poste dans `PosteRepository` (retourne `404 Not Found` si inexistant).
- **Immuabilité d'un incident `FERME`** : `changerStatut` et `assignerTechnicien` refusent toute modification d'un incident déjà fermé (`409 Conflict`).
- **Validation du statut** : un statut `null` dans `changerStatut` renvoie `400 Bad Request`.
- **`NullPointerException` à l'assignation** : correction de `Incident.nettoieEtSetTechnicienAssigne` pour nettoyer le paramètre reçu au lieu du champ `null`.
- **Cast d'énumération par défaut** : correction dans `PosteController.creer` lorsque `etat` est omis dans le JSON.

## Code smells réusinés

- **Primitive Obsession** : remplacement des chaînes `String` par les énumérations `Priorite`, `Statut` et `Etat`.
- **Nombres magiques & conditions répétées** : extraction des facteurs et plafonds dans `Constants` et `Priorite`, simplification de `calculerDelaiCibleHeures`.
- **Long Method & sortie console** : découpage de `assignerTechnicien` (délégation à `Incident`) et remplacement de `System.out.println` par un logger **SLF4J**.

## Fonctionnalités ajoutées (v1.1.0 — SemVer MINEUR)

Tous les ajouts ci-dessous sont rétrocompatibles avec la v1.0.0 (nouveaux endpoints et paramètres optionnels), ce qui justifie une montée de version **MINEURE (`v1.1.0`)** :

1. **Filtrage et recherche des incidents** (`GET /api/incidents?...`) par mot-clé, local, priorité, statut et plage de dates.
2. **Export CSV** (`GET /api/incidents/export`) respectant les mêmes filtres.
3. **Historique des changements de statut** (`GET /api/incidents/{id}/historique`) avec horodatage de chaque transition.
4. **Statistiques par local** (`GET /api/statistiques/locaux` et `GET /api/statistiques/locaux/{localId}`) : incidents ouverts, temps moyen de résolution et poste le plus signalé.

## Pipeline CI/CD & Conteneurisation

- `Dockerfile` multi-stage Alpine (`eclipse-temurin:25-jdk-alpine` → `eclipse-temurin:25-jre-alpine`, utilisateur non-root `appuser`, port `8080`).
- Workflow GitHub Actions indépendant (`.github/workflows/ci.yml`) : build Maven avec cache, tests JUnit/Mockito, rapport JaCoCo, analyse SonarCloud, scan de vulnérabilités Trivy, publication de l'image sur GHCR (`ghcr.io/equipe-09-incidents-labo/incidents-labo-backend`) et création automatique de GitHub Release sur tag `v*.*.*`.

## Déploiement Kubernetes (AKS & Helm)

Le chart Helm complet (backend, frontend, `ConfigMap`, `Secret`, `Services` et `Ingress` NGINX) se trouve dans `helm/incidents-labo/`.

```bash
# Connecter kubectl au cluster AKS
az aks get-credentials --resource-group rg-incidents-labo-ncus --name aks-incidents-labo

# Installer ou mettre à jour l'application via Helm
helm lint ./helm/incidents-labo
helm upgrade --install incidents-labo ./helm/incidents-labo \
  --namespace incidents-labo \
  --create-namespace

# Vérifier les pods, services et l'Ingress
kubectl get pods,svc,ingress -n incidents-labo
```

L'Ingress NGINX route `/api` vers le service backend (`8080`) et `/` vers le service frontend (`8080`). Voir `CHANGELOG.md` pour l'historique détaillé des versions.
