# Documentation des dépendances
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

## Versions publiées à la date de référence

Le dépôt ne précise pas la date de début du mini-projet. Pour rendre la comparaison vérifiable, la date de référence utilisée ici est le 29 novembre 2026, date de création de l'issue C3. À cette date, les versions stables publiées étaient Logback 1.6.8 (19 novembre 2026), Apache POI 6.0.0 (22 octobre 2026) et Log4j 2.26.1 (29 juin 2026). La branche 2.26.x était la ligne la plus récente de Log4j; la ligne LTS 2.25.x avait aussi la version 2.25.6 depuis le 26 novembre 2026. La version 2.26.1 est retenue ici pour rester alignée sur `log4j-api` apporté par POI. Si la date officielle de début est différente, il faudra recalculer cette comparaison pour cette date.

Sources officielles : [annonces Logback](https://logback.qos.ch/news.html), [historique Apache POI](https://poi.apache.org/changes.html), [versions Log4j](https://logging.apache.org/log4j/2.x/download.html) et [notes de version Log4j](https://logging.apache.org/log4j/2.x/release-notes.html).