# TaskFlow 1.2.0

TaskFlow est une application Java en console qui permet à une équipe de soutien de gérer ses tâches : ajout, priorité, échéance, suivi du statut, sauvegarde, export vers Excel et résumé envoyé au service de rapports. La version 1.2.0 ajoute les tests automatisés, la configuration par environnement, l'image Docker et un pipeline GitHub Actions qui construit, teste et publie chaque version.

La documentation complète du projet, avec toutes les commandes et les captures d'écran, se trouve dans [`docs/Documentation_TaskFlow.docx`](docs/Documentation_TaskFlow.docx).

## Équipe 05
- Abd El Illah Kasbadji
- Asma Noufel
- Fairouz Maameri
- Nour Zaguia
- Yasmina Belambri

## Les fonctionnalités disponibles

| Option | Fonctionnalité | Description |
| --- | --- | --- |
| 1 | Ajouter une tâche | Créer une tâche avec un titre obligatoire, une priorité et une échéance facultative. |
| 2 | Afficher les tâches | Afficher l’identifiant, le titre, la priorité, l’échéance et le statut de chaque tâche. |
| 3 | Terminer une tâche | Marquer une tâche comme terminée à partir de son identifiant. |
| 4 | Modifier la priorité | Attribuer la priorité Basse, Normale ou Élevée à une tâche. |
| 5 | Gérer l’échéance | Définir, modifier ou retirer l’échéance d’une tâche. |
| 6 | Sauvegarder | Enregistrer toutes les tâches dans le fichier de données. |
| 7 | Exporter vers Excel | Exporter toutes les tâches dans un classeur Excel (`.xlsx`). |
| 8 | Envoyer un résumé | Afficher le nombre de tâches par statut et en retard, l’adresse du service de rapports et la clé masquée; l’envoi est simulé. |
| 0 | Quitter | Sauvegarder les tâches, puis fermer l’application. |

TaskFlow tient aussi un journal de son fonctionnement dans `logs/taskflow.log` (voir la section « Le journal »).

## La version du JDK et les prérequis

- JDK 26 pour construire le projet, et Java 26 ou plus récent pour exécuter le JAR (le code est compilé pour Java 26).
- Docker Desktop pour lancer TaskFlow dans un conteneur ou installer une version publiée.
- Une connexion Internet lors de la première utilisation de Maven Wrapper.
- Aucune installation manuelle de Maven n'est nécessaire.

Maven Wrapper utilise automatiquement la version 3.10.2 de Maven définie dans le fichier `.mvn/wrapper/maven-wrapper.properties`.

## Configuration par environnement

Le même JAR peut être lancé avec les environnements `dev`, `test` ou `prod`. L'environnement est choisi par `APP_ENV`; `dev` est utilisé par défaut.

Les fichiers disponibles, dans `src/main/resources`, sont :

- `application.properties` : valeurs de base;
- `application-dev.properties` : réglages de développement;
- `application-test.properties` : réglages de test;
- `application-prod.properties` : réglages de production.

L'ordre de priorité, du plus fort au plus faible, est :

1. Paramètre `-D`, placé avant `-jar`;
2. Variable d'environnement;
3. Fichier de l'environnement;
4. Fichier de base.

| Variable | Paramètre `-D` | Réglage |
| --- | --- | --- |
| `APP_ENV` | `app.env` | Environnement dev, test ou prod |
| `TASKFLOW_DONNEES` | `taskflow.donnees` | Chemin du fichier TSV (par défaut `data/taches.tsv`) |
| `TASKFLOW_EXPORTS` | `taskflow.exports` | Dossier des classeurs Excel (par défaut `exports`) |
| `RAPPORTS_URL` | `rapports.url` | Adresse du service de rapports |
| `RAPPORTS_CLE` | `rapports.cle` | Clé secrète du service de rapports (obligatoire) |

TaskFlow refuse de démarrer si `RAPPORTS_CLE` est absente ou vide, ou si `APP_ENV` désigne un environnement inconnu. La clé ne doit jamais être enregistrée dans le dépôt : copiez `.env.example` vers `.env`, inscrivez la clé de test, puis chargez les variables dans le terminal. Le fichier `.env` est ignoré par Git.

```bash
cp .env.example .env
set -a; source .env; set +a
```

## Construire et lancer

Les commandes doivent être lancées depuis la racine du dépôt (là où se trouve `pom.xml`).

### Construction sous Linux et macOS

```bash
./mvnw clean package
```

### Construction sous Windows (PowerShell)

```powershell
.\mvnw.cmd clean package
```

### Exécution de l'application

Après la construction, Maven génère deux fichiers JAR dans le dossier `target/`. Leur nom reprend la version déclarée dans `pom.xml` :

- `taskflow-<version>.jar` : JAR standard.
- `taskflow-<version>-jar-with-dependencies.jar` : JAR exécutable contenant les dépendances.

Après avoir chargé les variables du fichier `.env`, lancez TaskFlow depuis la racine du dépôt, version 1.2.0 :

```bash
java -jar target/taskflow-1.2.0-jar-with-dependencies.jar
```

La commande suivante fonctionne quelle que soit la version déclarée dans `pom.xml` :

```bash
java -jar target/*-jar-with-dependencies.jar
```

Si les caractères spéciaux s'affichent incorrectement sous Windows (PowerShell), utiliser les commandes suivantes :

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$jar = Get-ChildItem target/*-jar-with-dependencies.jar | Select-Object -First 1
java "-Dstdout.encoding=UTF-8" -jar $jar.FullName
```

Le JAR exécutable est généré automatiquement pendant la phase `package` grâce au plugin `maven-assembly-plugin`, avec `Main` comme classe principale.

### Tests et couverture

```bash
./mvnw verify
```

Cette commande compile le projet, lance les tests JUnit et produit le rapport de couverture JaCoCo dans `target/site/jacoco/index.html`.

### Lancer avec Docker

Après `./mvnw clean package`, le fichier `compose.yaml` construit l'image `taskflow:1.2.0` et lance TaskFlow avec un volume pour les données et le dossier `exports/` monté sur le poste :

```bash
docker compose build
docker compose run --rm taskflow
docker compose down -v
```

### Installer une version publiée

Chaque fusion dans `main` publie une image dans GitHub Container Registry : https://github.com/nourzaguia/TaskFlow/pkgs/container/taskflow. L'installation d'une version et le retour à la version précédente sont décrits dans la section 8 de la documentation.

### Rejouer les scénarios de vérification

Depuis la racine du dépôt, le script suivant construit le projet, rejoue les scénarios de `verification/scenarios/` et compare chaque sortie à sa référence. TaskFlow refusant de démarrer sans clé du service de rapports, la variable `RAPPORTS_CLE` doit être définie : copier `.env.example` vers `.env`, y inscrire la clé de test, puis charger ses variables avant de lancer le script. Aucune ligne de différence ne doit s'afficher :

```bash
set -a; source .env; set +a
./verification/rejouer.sh
```

## Un exemple d'utilisation

| Étape | Action | Résultat attendu |
| --- | --- | --- |
| 1 | Lancer l’application. | Les tâches existantes sont chargées. |
| 2 | Saisir `1`. | Le formulaire d’ajout apparaît. |
| 3 | Saisir `Préparer la présentation` comme titre. | Le titre est accepté. |
| 4 | Saisir `Élevée` comme priorité. | La priorité est définie. |
| 5 | Saisir `2026-11-15` comme échéance. | La tâche est créée avec le statut « À faire ». |
| 6 | Saisir `2`. | La nouvelle tâche apparaît dans la liste. |
| 7 | Saisir `3`, puis l’identifiant `1`. | La tâche `1` passe au statut « Terminée ». |
| 8 | Saisir `6`. | Les tâches sont sauvegardées. |
| 9 | Saisir `0`. | L’application se ferme. |
| 10 | Relancer l’application et saisir `2`. | La tâche est toujours présente avec le statut « Terminée ». |

## L’emplacement et le format du fichier de données

Par défaut, les tâches sont enregistrées dans `data/taches.tsv`, chemin relatif au dossier courant (le dossier depuis lequel Java est lancé). Pour utiliser un autre fichier, définissez la variable `TASKFLOW_DONNEES` ou le paramètre `taskflow.donnees`, placé avant `-jar`, par exemple :

```sh
java -Dtaskflow.donnees="C:/chemin/vers/TaskFlow/data/taches.tsv" -jar taskflow-1.2.0-jar-with-dependencies.jar
```

Le format TSV reste compatible avec les fichiers des versions 1.0.0 et 1.1.0.

Chaque ligne représente une tâche et contient cinq champs séparés par des tabulations :
1. Identifiant.
2. Titre.
3. Priorité : `Basse`, `Normale` ou `Élevée`.
4. Échéance au format `AAAA-MM-JJ`, ou champ vide si aucune échéance.
5. Statut : `false` pour une tâche à faire et `true` pour une tâche terminée.

## Le fonctionnement de la sauvegarde et du rechargement

1. L’option `6` du menu permet de sauvegarder les tâches. Le dossier et le fichier de données sont créés au besoin. Chaque sauvegarde remplace le contenu du fichier par la liste actuelle des tâches.
2. Une sauvegarde est également effectuée lorsque l’utilisateur choisit `0` pour quitter.
3. Au démarrage, l’application recharge automatiquement les tâches depuis le fichier de données.
4. Si le fichier n’existe pas, l’application démarre avec une liste vide. Si le fichier est illisible ou mal formé, elle affiche un message d’erreur et interrompt son démarrage.

## L’export vers Excel

L’option `7` du menu exporte toutes les tâches dans un classeur Excel (`.xlsx`), qui peut être ouvert dans Excel ou LibreOffice.

1. Choisir `7` dans le menu.
2. Saisir le nom du fichier, ou appuyer sur Entrée pour utiliser le nom par défaut `taches.xlsx`. L’extension `.xlsx` est ajoutée si elle est absente : `rapport` devient `rapport.xlsx`.
3. Le classeur est créé dans le dossier `exports/` (ou dans le dossier défini par `TASKFLOW_EXPORTS`), qui est créé au besoin et ignoré par Git. Un fichier existant du même nom est remplacé.

Le classeur contient une feuille `Tâches` : une ligne d’en-tête, puis une ligne par tâche, avec une colonne par information.

| Colonne | Contenu |
| --- | --- |
| Identifiant | Identifiant numérique de la tâche. |
| Titre | Titre de la tâche. |
| Priorité | `Basse`, `Normale` ou `Élevée`. |
| Échéance | Date au format `AAAA-MM-JJ`, ou cellule vide si la tâche n’a pas d’échéance. |
| Statut | `À faire` ou `Terminée`. |

Chaque export réussi est consigné dans `logs/taskflow.log`, avec le nombre de tâches exportées et le nom du fichier.

Si la liste des tâches est vide, l’option 7 affiche « Aucune tâche à exporter. » et revient à l’invite du menu. Aucun nom de fichier n’est demandé et aucun classeur Excel n’est créé.

## Le journal

TaskFlow écrit un journal dans le fichier `logs/taskflow.log`, relatif au dossier courant (le dossier depuis lequel Java est lancé). Le dossier `logs` est créé au besoin et il est ignoré par Git.

Chaque ligne contient la date, le niveau, la classe et le message, par exemple :

```text
2026-12-02 16:05:28.662 INFO  GestionTaches - Tâche 4 ajoutée
```

Événements journalisés :

| Niveau | Événements |
| --- | --- |
| INFO | Démarrage et arrêt, nombre de tâches chargées, sauvegarde réussie, export réussi |
| WARN | Saisie invalide refusée, identifiant inconnu, tâche déjà terminée |
| ERROR | Fichier de données illisible ou mal formé, échec d’une sauvegarde ou d’un export (avec l’exception) |

Le journal ne s’affiche pas dans la console : les messages destinés à l’utilisateur restent inchangés. Pour protéger les données, seuls les identifiants des tâches sont journalisés, jamais leur titre.

## Documentation

| Fichier | Contenu |
| --- | --- |
| [`docs/Documentation_TaskFlow.docx`](docs/Documentation_TaskFlow.docx) | Documentation complète de TaskFlow 1.2.0 : démarrage, architecture, tests, configuration, Docker, intégration continue, livraison et contribution |
| [`docs/refactoring.md`](docs/refactoring.md) | Filet de sécurité, diagnostic des mauvaises odeurs et refactorings avant/après (mini-projet 2) |
| [`docs/build.md`](docs/build.md) | Structure Maven, rôle du `pom.xml`, dépendances, problème Log4j et justification des versions (mini-projet 2) |
| [`docs/verification.md`](docs/verification.md) | Scénarios de vérification et résultats (mini-projet 2) |
| [`docs/organisation.md`](docs/organisation.md) | Organisation de l'équipe, backlog et contribution de chaque membre (mini-projet 2) |

## Limites et anomalies connues


- L’export remplace sans confirmation un classeur existant du même nom.
- Il n’est pas possible de supprimer une tâche.
- Le fichier de données ne doit pas être modifié à la main : une ligne mal formée empêche le démarrage de l’application.
- Sous Windows, les caractères accentués peuvent s’afficher incorrectement sans les commandes d’encodage indiquées plus haut.
- Un titre contenant une tabulation est accepté, mais rend le fichier de données mal formé au prochain démarrage (la tabulation sépare les champs du fichier).