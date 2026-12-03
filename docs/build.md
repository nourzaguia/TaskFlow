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

Le JAR généré possède une taille d'environ 20 Ko. Les bibliothèques externes ne semblent pas être intégrées directement dans ce JAR. Leur présence augmente cependant la taille totale nécessaire à l'exécution de l'application.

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