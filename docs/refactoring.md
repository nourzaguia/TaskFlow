# Refactoring

## Filet de sécurité

- Étiquette `v1.0.0` sur le commit remis au mini-projet 1.
- `verification/scenarios/` : 9 scénarios de saisies.
- `verification/references/` : sorties produites avec la version `v1.0.0`.
- `verification/donnees/` : fichiers de données de départ.
- `verification/rejouer.sh` : rejoue tous les scénarios et compare chaque sortie à sa référence avec `diff`.

Après chaque pas de refactoring, `./verification/rejouer.sh` ne doit afficher aucune ligne de `diff`.

## Diagnostic des mauvaises odeurs

Emplacements au commit de l'étiquette `v1.0.0`.

| Identifiant | Odeur | Emplacement | Pourquoi c'est gênant | Refactoring prévu |
|---|---|---|---|---|
| R1 | Classe trop chargée (faible cohésion) | `Main.java`, classe `Main`, lignes 8–298 | Le menu, la saisie, l'affichage et l'appel à la sauvegarde sont dans une seule classe de près de 300 lignes. | Extract Class : `InterfaceConsole` |
| R2 | Chaîne magique dupliquée | `FichierTaches.java`, `sauvegarder()` lignes 41–44 et `charger()` ligne 68 | Le séparateur `"\t"` est écrit 5 fois. Le changer à un seul endroit rend le fichier impossible à recharger. | Constante `SEPARATEUR` |
| R3 | Méthode trop longue | `FichierTaches.java`, `charger()`, lignes 53–102 | Lecture du fichier, découpage, validation et détection des doublons sont mêlés. | Extract Method : `convertirLigne()` |
| R4 | Paramètre booléen obscur | `GestionTaches.java`, `ajouter()`, ligne 25 | Le `false` ne dit pas qu'il signifie « À faire ». `true` compilerait et créerait une tâche terminée. | Méthode de fabrique `Tache.creerATFaire()` |
| R5 | Méthode trop longue | `Main.java`, `ajouter()`, lignes 106–164 | Saisie et validation du titre, de la priorité et de l'échéance, création et affichage dans une seule méthode. | Extract Method : `saisirTitre()`, `saisirPriorite()`, `saisirEcheance()`, `afficherTacheAjoutee()` |
| R6 | Nom mystérieux | `Main.java`, `afficher()`, lignes 193–223; `Tache.java`, `afficherEcheance()`, ligne 47 | `afficher()` ne dit pas ce qu'elle affiche; `afficherEcheance()` n'affiche rien, elle retourne un texte. | Rename : `afficherTaches()`, `formaterEcheance()` |
| R7 | Nombre magique | `FichierTaches.java`, `charger()`, lignes 70–87 | Le nombre de champs (5) et les indices 0 à 4 ne disent pas quel champ est lu. | Constantes `NOMBRE_CHAMPS`, `INDEX_ID`… `INDEX_STATUT` |

## Avant / après

### R1 — Extract Class

Pull request : [#60](https://github.com/nourzaguia/TaskFlow/pull/60)

Avant :

```java
public class Main {
    private final Scanner clavier = new Scanner(System.in, "UTF-8");
    private GestionTaches gestion;
    public static void main(String[] args) { … }
    private void afficherMenu() { … }
    private void ajouter() { … }
    // … près de 300 lignes : saisie, affichage, échéance, priorité, sauvegarde
}
```

Après :

```java
public class Main {
    public static void main(String[] args) {
        new InterfaceConsole().executer();
    }
}
```

Ce que ça facilite : l'interaction avec l'utilisateur (`InterfaceConsole`), la gestion des tâches (`GestionTaches`) et le fichier (`FichierTaches`) sont séparés. L'export Excel et la journalisation pourront être ajoutés sans toucher au menu.

### R5 — Extract Method

Pull request : [#43](https://github.com/nourzaguia/TaskFlow/pull/43)

Avant :

```java
private void ajouter() {
    try {
        String titre;
        while (true) {
            titre = saisirAjout("Titre : ");
            if (!titre.isBlank()) break;
            // …
        }
        // … boucle de saisie de la priorité
        // … boucle de saisie de l'échéance
        Tache tache = gestion.ajouter(titre, priorite, echeance);
        // … 6 lignes d'affichage
    } catch (Annulation e) { … }
}
```

Après :

```java
private void ajouter() {
    try {
        String titre = saisirTitre();
        Priorite priorite = saisirPriorite();
        LocalDate echeance = saisirEcheance();
        Tache tache = gestion.ajouter(titre, priorite, echeance);
        afficherTacheAjoutee(tache);
    } catch (Annulation e) { … }
}
```

Ce que ça facilite : `ajouter()` se lit comme une suite d'étapes, et `saisirPriorite()` et `saisirEcheance()` peuvent être réutilisées par d'autres commandes.

### R6 — Rename

Pull request : [#45](https://github.com/nourzaguia/TaskFlow/pull/45)

Avant :

```java
case "2" -> afficher();
public String afficherEcheance() { return echeance == null ? "Aucune" : echeance.toString(); }
```

Après :

```java
case "2" -> afficherTaches();
public String formaterEcheance() { return echeance == null ? "Aucune" : echeance.toString(); }
```

Ce que ça facilite : le nom dit ce que fait la méthode; on sait que `formaterEcheance()` retourne un texte, réutilisable pour l'export Excel.

### R7 — Constantes

Pull request : [#59](https://github.com/nourzaguia/TaskFlow/pull/59)

Avant :

```java
if (champs.length != 5) { … }
int id = Integer.parseInt(champs[0]);
boolean terminee = Boolean.parseBoolean(champs[4]);
```

Après :

```java
private static final int NOMBRE_CHAMPS = 5;
private static final int INDEX_ID = 0;
private static final int INDEX_STATUT = 4;
// …
if (champs.length != NOMBRE_CHAMPS) { … }
int id = Integer.parseInt(champs[INDEX_ID]);
boolean terminee = Boolean.parseBoolean(champs[INDEX_STATUT]);
```

Ce que ça facilite : chaque indice dit quel champ il lit; ajouter un champ au fichier se fait en changeant les constantes.