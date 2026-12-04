# Construction et dépendances de TaskFlow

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
├── verification/            scénarios rejouables et références
└── docs/                    documentation
```

Les sources ont été déplacées vers `src/main/java` avec `git mv`, pour conserver leur historique. Les dossiers `target/` et `logs/` sont ignorés par Git : aucun fichier produit par le build n'est versionné.

## Rôle de chaque partie du pom.xml

| Partie | Contenu dans TaskFlow | Rôle |
| --- | --- | --- |
| `modelVersion` | `4.0.0` | Version du format du `pom.xml`. |
| `groupId` | `ca.inf1763.equipe05` | Coordonnée : l'organisation ou l'équipe qui produit le projet. |
| `artifactId` | `taskflow` | Coordonnée : le nom du projet. |
| `version` | `1.1.0-SNAPSHOT` pendant le développement, `1.1.0` à la livraison | Coordonnée : la version du projet. |
| `properties` | `maven.compiler.release` = 26, `project.build.sourceEncoding` = UTF-8 | Version de Java identique à celle du README et encodage des sources en UTF-8. |
| `dependencies` | logback-classic, poi-ooxml, log4j-to-slf4j | Les bibliothèques utilisées par TaskFlow, chacune avec une `<version>` explicite. |
| `build` / `plugins` | maven-assembly-plugin 3.7.1 | Les plugins qui ajoutent des étapes à la construction, chacun avec une `<version>` explicite. |

Les trois coordonnées `groupId:artifactId:version` identifient TaskFlow de façon unique : `ca.inf1763.equipe05:taskflow:1.1.0-SNAPSHOT`.

## Arbre des dépendances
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
## Dépendances directes et transitives

Les dépendances directes sont déclarées dans le fichier pom.xml :
- logback-classic : implémentation de la journalisation.
- poi-ooxml : exportation des tâches vers Excel.
- log4j-to-slf4j : redirection des journaux Log4j vers SLF4J.

Les dépendances transitives sont automatiquement récupérées par Maven, car elles sont nécessaires au fonctionnement des dépendances directes.

## Portée des dépendances

La portée compile signifie que les dépendances sont disponibles lors de la compilation, des tests et de l'exécution.

## Plugin utilisé pour l'artefact

Le JAR exécutable est produit par le plugin `maven-assembly-plugin` (version 3.7.1), configuré dans la partie `<build>` du `pom.xml` :

| Élément | Rôle |
| --- | --- |
| `mainClass` = `Main` | Indique la classe principale dans le manifeste du JAR, pour que `java -jar` sache quelle classe lancer. |
| `descriptorRef` = `jar-with-dependencies` | Produit un JAR qui contient les classes de TaskFlow et toutes ses dépendances. |
| `phase` = `package` | Rattache le plugin à la phase `package` du cycle de vie. |
| `goal` = `single` | Le but du plugin qui construit le JAR. |

## Phases du cycle de vie

La commande `./mvnw clean package` exécute :

1. `clean` : supprime le dossier `target/`.
2. `compile` : compile les sources de `src/main/java` et copie les ressources de `src/main/resources`.
3. `test` : exécute les tests (aucun test automatisé pour l'instant; ils seront introduits au mini-projet 3).
4. `package` : produit le JAR standard, puis `maven-assembly-plugin` produit le JAR exécutable avec ses dépendances.

Chaque phase exécute aussi toutes les phases qui la précèdent : demander `package` déclenche `compile` et `test`.

## Taille du JAR

Maven produit deux fichiers JAR pendant la phase `package` :

- `target/taskflow-<version>.jar` : le JAR standard, d'environ 20 557 octets (20,56 Ko).
- `target/taskflow-<version>-jar-with-dependencies.jar` : le JAR exécutable avec les dépendances intégrées, d'environ 20 935 306 octets (20,94 Mo).

Ces tailles ont été mesurées avec la version `1.1.0-SNAPSHOT` et peuvent varier selon les versions des dépendances. Le JAR standard n'intègre pas les bibliothèques externes; le JAR `jar-with-dependencies` les inclut.

## Présence de slf4j-api

La bibliothèque slf4j-api apparaît dans l'arbre des dépendances sans être déclarée directement dans pom.xml, car elle constitue une dépendance transitive de logback-classic.

## Unification de la journalisation

Apache POI utilise l'API Log4j. Pour éviter d'utiliser plusieurs implémentations de journalisation, la dépendance log4j-to-slf4j a été ajoutée.

Elle redirige les journaux Log4j vers SLF4J, puis vers Logback.

Un test d'exportation Excel a été effectué avec succès, sans message Log4j visible lors de l'exportation.

## Justification des versions

La gestion sémantique des versions repose sur le format MAJEUR.MINEUR.CORRECTIF.

- MAJEUR : changements potentiellement incompatibles.
- MINEUR : ajout de fonctionnalités compatibles.
- CORRECTIF : correction de problèmes.

Les dépendances directes utilisent les versions fixes suivantes :

- logback-classic 1.6.8 : journalisation avec Logback.
- poi-ooxml 6.0.0 : prise en charge des fichiers Excel.
- log4j-to-slf4j 2.26.1 : redirection des journaux Log4j, avec une version identique à celle de log4j-api.

Ces trois versions ne comportent aucun suffixe SNAPSHOT, alpha, beta ou RC.


Sources officielles : [annonces Logback](https://logback.qos.ch/news.html), [historique Apache POI](https://poi.apache.org/changes.html), [versions Log4j](https://logging.apache.org/log4j/2.x/download.html) et [notes de version Log4j](https://logging.apache.org/log4j/2.x/release-notes.html).