# Construction et dépendances de TaskFlow

## 4. Construction et tests

Depuis la racine du dépôt, les commandes suivantes construisent le projet et produisent le rapport de couverture :

### Windows

```powershell
.\mvnw.cmd verify
```

### Linux et macOS

```bash
./mvnw verify
```

La phase `verify` compile les sources, exécute les tests JUnit, génère le rapport JaCoCo puis construit les artefacts Maven.

Les tests sont organisés dans `src/test/java` :

| Classe | Responsabilité |
| --- | --- |
| `TacheTest` | Construction, changement de statut, priorité, échéance et détection du retard |
| `GestionTachesTest` | Ajout des tâches et gestion des identifiants |
| `FichierTachesTest` | Sauvegarde, rechargement et rejet des données invalides |
| `PrioriteTest` | Lecture et validation des valeurs de priorité |

Le rapport JaCoCo est généré dans `target/site/jacoco/index.html`. Ouvrez ce fichier dans un navigateur pour consulter la couverture par classe.

Résultat obtenu lors de la vérification A2 :

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Les classes de logique et de persistance atteignent les taux de couverture suivants :

| Classe | Couverture des lignes |
| --- | --- |
| `Tache` | 100 % |
| `GestionTaches` | 100 % |
| `FichierTaches` | 100 % |
| `Priorite` | 100 % |

Les captures de la fin de `./mvnw verify` et de la page d'accueil JaCoCo doivent être conservées dans la documentation ou jointes à la pull request pour fournir une preuve visuelle du résultat.

## Structure du projet Maven

TaskFlow suit la structure standard de Maven :

```text
TaskFlow/
├── pom.xml                  description du projet et de sa construction
├── mvnw, mvnw.cmd           Maven Wrapper (Linux/macOS et Windows)
├── .mvn/wrapper/            version de Maven utilisée par le wrapper
├── src/main/java/           sources Java
├── src/main/resources/      ressources copiées dans le JAR (logback.xml)
├── target/                  fichiers produits par le build (ignoré par Git)
├── verification/            scénarios rejouables, références et données de départ
└── docs/                    documentation
```

Les sources ont été déplacées vers `src/main/java` avec `git mv`, pour conserver leur historique. Les dossiers `target/` et `logs/` sont ignorés par Git : aucun fichier produit par le build ou par l'exécution n'est versionné.

## Maven Wrapper

Le Maven Wrapper est versionné avec le projet : `mvnw` (Linux et macOS), `mvnw.cmd` (Windows) et `.mvn/wrapper/maven-wrapper.properties`. Ce dernier fixe la version de Maven utilisée par toute l'équipe : Apache Maven 3.10.2. Au premier lancement, le wrapper la télécharge; il n'est donc pas nécessaire d'installer Maven.

Le fichier `mvnw` est enregistré dans Git avec le droit d'exécution (`git ls-files -s mvnw` affiche `100755`), et `.gitattributes` lui impose des fins de ligne Unix (`eol=lf`) : `./mvnw` fonctionne ainsi depuis un clone neuf sous macOS et Linux.

## Rôle de chaque partie du pom.xml

| Partie | Contenu dans TaskFlow | Rôle |
| --- | --- | --- |
| `modelVersion` | `4.0.0` | Version du format du `pom.xml`. |
| `groupId` | `ca.inf1763.equipe05` | Coordonnée : l'organisation ou l'équipe qui produit le projet. |
| `artifactId` | `taskflow` | Coordonnée : le nom du projet, repris dans le nom du JAR. |
| `version` | `1.1.0-SNAPSHOT` pendant le développement, `1.1.0` à la livraison | Coordonnée : la version du projet. `SNAPSHOT` signifie « en développement, pas encore publiée ». |
| `properties` | `maven.compiler.release` = 26, `project.build.sourceEncoding` = UTF-8 | Version de Java identique à celle du README et encodage des sources en UTF-8. |
| `dependencies` | logback-classic, poi-ooxml, log4j-to-slf4j | Les bibliothèques utilisées par TaskFlow, chacune avec une `<version>` explicite. |
| `build` / `plugins` | maven-assembly-plugin 3.7.1 | Les plugins qui ajoutent des étapes à la construction, chacun avec une `<version>` explicite. |

Les trois coordonnées `groupId:artifactId:version` identifient TaskFlow de façon unique : `ca.inf1763.equipe05:taskflow:1.1.0-SNAPSHOT`.

## Arbre des dépendances

Sortie de `./mvnw dependency:tree` :

```text
ca.inf1763.equipe05:taskflow:jar:1.1.0-SNAPSHOT
+- ch.qos.logback:logback-classic:jar:1.6.8:compile
|  +- ch.qos.logback:logback-core:jar:1.6.8:compile
|  \- org.slf4j:slf4j-api:jar:2.0.19:compile
+- org.apache.poi:poi-ooxml:jar:6.0.0:compile
|  +- org.apache.poi:poi:jar:6.0.0:compile
|  |  +- commons-codec:commons-codec:jar:1.23.0:compile
|  |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
|  |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
|  +- org.apache.poi:poi-ooxml-lite:jar:6.0.0:compile
|  +- org.apache.xmlbeans:xmlbeans:jar:5.4.1:compile
|  +- org.apache.commons:commons-compress:jar:1.28.0:compile
|  |  \- org.apache.commons:commons-lang3:jar:3.18.0:compile
|  +- commons-io:commons-io:jar:2.22.0:compile
|  +- com.github.virtuald:curvesapi:jar:1.08:compile
|  +- org.apache.logging.log4j:log4j-api:jar:2.26.1:compile
|  \- org.apache.commons:commons-collections4:jar:4.6.0:compile
\- org.apache.logging.log4j:log4j-to-slf4j:jar:2.26.1:compile
```

### Lecture de l'arbre

- La première ligne est TaskFlow lui-même, avec ses coordonnées.
- Les lignes au premier niveau (`+-` et `\-` sans retrait) sont les **dépendances directes**, déclarées dans le `pom.xml`.
- Les lignes en retrait sont des **dépendances transitives** : Maven les ajoute automatiquement parce qu'une dépendance directe en a besoin.
- Le dernier mot de chaque ligne est la **portée** (`compile`).
- `log4j-to-slf4j` n'affiche aucune dépendance en dessous. Elle a pourtant besoin de `log4j-api` et de `slf4j-api`, mais ces deux bibliothèques sont déjà présentes plus haut dans l'arbre : Maven ne garde qu'un exemplaire de chaque bibliothèque et ne la répète pas.

## Dépendances directes et transitives

TaskFlow déclare trois dépendances directes :

- `logback-classic` : implémentation de la journalisation;
- `poi-ooxml` : export des tâches vers un classeur Excel (`.xlsx`);
- `log4j-to-slf4j` : redirection des journaux Log4j d'Apache POI vers SLF4J (voir « Le problème Log4j »).

L'arbre en contient 17 au total : les 14 autres sont transitives, récupérées par Maven parce que les dépendances directes en ont besoin. Par exemple, `poi-ooxml` apporte `poi`, `xmlbeans` et `commons-compress`, qui apporte à son tour `commons-lang3`.

### Présence de slf4j-api

`slf4j-api` apparaît dans l'arbre sans être déclarée dans le `pom.xml`, car c'est une dépendance transitive de `logback-classic` : Logback est une implémentation de l'API SLF4J et déclare en avoir besoin. Le code de TaskFlow utilise directement cette API (`Logger` et `LoggerFactory`), et Maven la fournit à la compilation et à l'exécution.

## Portée des dépendances

Toutes les dépendances de TaskFlow ont la portée `compile` : elles sont disponibles pour compiler, tester et exécuter le programme, et elles sont livrées avec l'application. TaskFlow n'a encore aucune dépendance de portée `test` : les tests automatisés seront introduits au mini-projet 3.

## Effet sur la taille du JAR livré

Maven produit deux fichiers JAR pendant la phase `package` :

| Fichier | Contenu | Taille mesurée |
| --- | --- | --- |
| `target/taskflow-<version>.jar` | Les classes de TaskFlow et `logback.xml` seulement | environ 20 557 octets (20,56 Ko) |
| `target/taskflow-<version>-jar-with-dependencies.jar` | Les classes de TaskFlow et les 17 dépendances de portée `compile`, directes et transitives | environ 20 935 306 octets (20,94 Mo) |

Ces tailles ont été mesurées avec la version `1.1.0-SNAPSHOT`. Le JAR livré est environ mille fois plus lourd que le code de TaskFlow : chaque dépendance de portée `compile`, y compris les transitives, y est copiée. L'essentiel vient d'Apache POI et de ses dépendances transitives; Logback et SLF4J pèsent beaucoup moins. Ajouter une dépendance a donc un coût direct sur la taille du fichier à installer.

## Plugin utilisé pour l'artefact

Le JAR exécutable est produit par le plugin `maven-assembly-plugin` (version 3.7.1), configuré dans la partie `<build>` du `pom.xml` :

| Élément | Rôle |
| --- | --- |
| `mainClass` = `Main` | Écrit `Main-Class: Main` dans le manifeste du JAR, pour que `java -jar` sache quelle classe lancer. |
| `descriptorRef` = `jar-with-dependencies` | Recette fournie par le plugin : un JAR qui contient les classes de TaskFlow et toutes ses dépendances. |
| `phase` = `package` | Rattache le plugin à la phase `package` du cycle de vie. |
| `goal` = `single` | Le but du plugin qui construit le JAR. |

## Phases du cycle de vie

La commande `./mvnw clean package` exécute :

1. `clean` : supprime le dossier `target/`, pour repartir de zéro.
2. `validate` : vérifie que le projet est correct.
3. `compile` : copie les ressources de `src/main/resources` (dont `logback.xml`) dans `target/classes`, puis compile les sources de `src/main/java`.
4. `test` : exécute les tests. TaskFlow n'a encore aucun test automatisé (mini-projet 3).
5. `package` : produit le JAR standard, puis `maven-assembly-plugin` (goal `single`) produit le JAR exécutable avec ses dépendances.

Une phase exécute toutes les phases qui la précèdent : demander `package` déclenche `validate`, `compile` et `test`. À l'inverse, `dependency:tree` est un goal de plugin (`plugin:goal`) : il exécute une seule tâche, hors du cycle de vie.

## Le problème Log4j

### Le message rencontré

Sans la dépendance `log4j-to-slf4j`, un export Excel affiche ce message dans la console, au milieu des messages destinés à l'utilisateur :

```text
Nom du fichier : 2026-12-04T03:00:13.690457Z main ERROR Log4j API could not find a logging provider.
Export réussi : 1 tâche(s) dans taches.xlsx.
```

L'export réussit, mais la console affiche une erreur qui ne vient pas de TaskFlow.

### La cause

TaskFlow journalise avec l'API SLF4J et son implémentation Logback. Apache POI, lui, journalise avec une autre API : `log4j-api`, qui arrive dans le projet comme dépendance transitive de `poi-ooxml`. Une API ne fait qu'exposer des méthodes : il lui faut une implémentation pour écrire les journaux. Aucune implémentation de Log4j n'étant présente, `log4j-api` le signale dans la console.

### La solution retenue

Plutôt que d'ajouter une seconde implémentation de journalisation, toute l'application passe par une seule : Logback. La dépendance `log4j-to-slf4j` est un **pont** : elle fournit à `log4j-api` une implémentation qui transmet chaque message à SLF4J.

```text
Apache POI → log4j-api → log4j-to-slf4j → slf4j-api → Logback → logs/taskflow.log
TaskFlow   →              slf4j-api     → Logback → logs/taskflow.log
```

Les journaux de POI suivent ainsi la configuration de `logback.xml` : ils vont dans `logs/taskflow.log` et ne s'affichent plus dans la console. La version du pont (2.26.1) est la même que celle de `log4j-api` apportée par POI, pour que les deux parties de Log4j restent compatibles.

### La vérification

Avec `log4j-to-slf4j`, le même export n'affiche plus aucun message de Log4j (scénario 9 de `docs/verification.md`).

## Justification des versions

La gestion sémantique des versions repose sur le format MAJEUR.MINEUR.CORRECTIF :

- MAJEUR : changements potentiellement incompatibles;
- MINEUR : ajout de fonctionnalités compatibles;
- CORRECTIF : correction de problèmes, sans changement de fonctionnalité.

Chaque bibliothèque utilise la dernière version stable publiée au début du mini-projet, avec une version fixe :

| Dépendance | Version | Justification |
| --- | --- | --- |
| `logback-classic` | 1.6.8 | Dernière version stable de Logback. Le chiffre CORRECTIF (8) indique une branche 1.6 déjà corrigée plusieurs fois. Elle apporte `slf4j-api` 2.0.19, l'API utilisée par le code. |
| `poi-ooxml` | 6.0.0 | Dernière version stable d'Apache POI. C'est une version MAJEURE : elle peut être incompatible avec le code écrit pour POI 5, mais TaskFlow n'avait aucun code POI avant le mini-projet 2; aucune migration n'est donc nécessaire. |
| `log4j-to-slf4j` | 2.26.1 | Même version que `log4j-api`, apportée par POI 6.0.0. Une version différente pourrait être incompatible avec l'API utilisée par POI. |

Aucune de ces versions ne comporte de suffixe `SNAPSHOT`, `alpha`, `beta` ou `RC` : ce sont des versions publiées et stables. Une version fixe (et non une plage ou « la dernière ») garantit que deux builds du même commit utilisent exactement les mêmes bibliothèques : le build reste reproductible.

Le plugin `maven-assembly-plugin` a lui aussi une version fixe (3.7.1). Sans `<version>`, Maven choisirait une version qui dépend de la version de Maven installée, et le JAR pourrait différer d'un poste à l'autre.

Sources officielles : [annonces Logback](https://logback.qos.ch/news.html), [historique Apache POI](https://poi.apache.org/changes.html), [versions Log4j](https://logging.apache.org/log4j/2.x/download.html) et [notes de version Log4j](https://logging.apache.org/log4j/2.x/release-notes.html).