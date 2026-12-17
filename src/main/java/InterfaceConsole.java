import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InterfaceConsole {
    private static final Logger LOG = LoggerFactory.getLogger(InterfaceConsole.class);

    private static final String FICHIER_EXPORT_PAR_DEFAUT = "taches.xlsx";
    private static final String EXTENSION_EXCEL = ".xlsx";

    private final Scanner clavier = new Scanner(System.in, "UTF-8");
    private GestionTaches gestion;
    private final FichierTaches fichier;
    private final ExportExcel export = new ExportExcel();
    private final Path dossierExports;
    private final ConfigurationTaches configuration;

    public InterfaceConsole() {
        this(null);
    }

    public InterfaceConsole(ConfigurationTaches configuration) {
        this.configuration = configuration;
        String donnees = configuration == null
                ? Path.of("data", "taches.tsv").toString()
                : configuration.getDonnees();
        String exports = configuration == null
                ? "exports"
                : configuration.getExports();
        fichier = new FichierTaches(Path.of(donnees));
        dossierExports = Path.of(exports);
    }

    public void executer() {
        System.out.println("TASKFLOW — Gestion des tâches\n");
        gestion = new GestionTaches(new ArrayList<>());

        try {
            gestion = new GestionTaches(fichier.charger());
            LOG.info("Nombre de tâches chargées : {}", gestion.getTaches().size());
            System.out.println("Tâches sauvegardées rechargées : "
                    + gestion.getTaches().size());
        } catch (IOException | SecurityException e) {
            LOG.error("Impossible de charger les données.", e);
            System.out.println("Erreur : le fichier de données est illisible ou mal formé.");
            System.out.println("Démarrage interrompu. Le fichier n'a pas été modifié.");
            return;
        }

        afficherMenu();

        try {
            while (true) {
                switch (saisir("Votre choix : ")) {
                    case "1" -> ajouter();
                    case "2" -> afficherTaches();
                    case "3" -> terminer();
                    case "4" -> modifierPriorite();
                    case "5" -> gererEcheance();
                    case "6" -> sauvegarder();
                    case "7" -> exporter();
                    case "8" -> envoyerResume();
                    case "0" -> {
                        if (sauvegarder()) {
                            quitter();
                            return;
                        }
                        System.out.println("La fermeture est annulée. Vous pouvez réessayer.");
                    }
                    default -> {
                        LOG.warn("Saisie refusée : option du menu invalide.");
                        System.out.println("Erreur : choisissez une option de 0 à 8.");
                    }
                }
                System.out.println();
            }
        } catch (FinSaisie e) {
            if (sauvegarder()) {
                quitter();
            } else {
                System.out.println("Les données n'ont pas été sauvegardées.");
            }
        }
    }

    private boolean sauvegarder() {
        System.out.println("\nSAUVEGARDE DES DONNÉES\n");

        try {
            fichier.sauvegarder(gestion.getTaches());
            List<Integer> ids = gestion.getTaches().stream()
                    .map(Tache::getId)
                    .toList();
            LOG.info("Sauvegarde réussie; identifiants des tâches : {}", ids);
            System.out.println("Sauvegarde réussie.");
            return true;
        } catch (IOException | SecurityException e) {
            LOG.error("Impossible de sauvegarder les données.", e);
            System.out.println("Erreur : impossible de sauvegarder les données.");
            return false;
        }
    }

    private void exporter() {
        System.out.println("\nEXPORTER LES TÂCHES VERS EXCEL\n");

        if (gestion.getTaches().isEmpty()) {
            System.out.println("Aucune tâche à exporter.");
            return;
        }

        System.out.println("Appuyez sur Entrée pour utiliser le nom " + FICHIER_EXPORT_PAR_DEFAUT + ".");

        String nom = saisir("Nom du fichier : ");
        if (nom.isEmpty()) {
            nom = FICHIER_EXPORT_PAR_DEFAUT;
        } else if (!nom.toLowerCase(Locale.ROOT).endsWith(EXTENSION_EXCEL)) {
            nom = nom + EXTENSION_EXCEL;
        }

        try {
            if (Files.notExists(dossierExports)) {
                Files.createDirectories(dossierExports);
            }
            Path chemin = dossierExports.resolve(nom);
            export.exporter(gestion.getTaches(), chemin);
            int nombre = gestion.getTaches().size();
            LOG.info("Export Excel réussi : {} tâche(s) dans {}", nombre, chemin.getFileName());
            System.out.println("Export réussi : " + nombre + " tâche(s) dans " + chemin + ".");
        } catch (IOException | InvalidPathException | SecurityException e) {
            LOG.error("Échec de l’export Excel.", e);
            System.out.println("Erreur : impossible d’exporter les tâches. "
                    + "Vérifiez que le chemin est valide, que le dossier existe et que le fichier est fermé dans Excel.");
        }
    }

    private void envoyerResume() {
        System.out.println("\nENVOI DU RÉSUMÉ\n");

        if (configuration == null) {
            System.out.println("Erreur : la configuration du service de rapports est absente.");
            return;
        }

        ResumeRapports resume =
                ResumeRapports.calculer(gestion.getTaches(), LocalDate.now());
        String adresse = configuration.getRapportsUrl();
        String cle = configuration.getRapportsCle();

        System.out.println("Résumé des tâches");
        System.out.println("À faire   : " + resume.aFaire());
        System.out.println("Terminées : " + resume.terminees());
        System.out.println("En retard : " + resume.enRetard());
        System.out.println("Adresse   : " + adresse);
        System.out.println("Clé       : " + ResumeRapports.masquerCle(cle));
        System.out.println("\nEnvoi simulé : aucun appel réseau effectué.");
        LOG.info("Résumé envoyé (simulation) au service de rapports : {}", adresse);
    }

    private void afficherMenu() {
        System.out.println("""
                1. Ajouter une tâche
                2. Afficher les tâches
                3. Marquer une tâche comme terminée
                4. Modifier la priorité d’une tâche
                5. Gérer l’échéance d’une tâche
                6. Sauvegarder les données
                7. Exporter les tâches vers Excel
                8. Envoyer un résumé au service de rapports
                0. Quitter

                """);
    }

    private String saisir(String message) {
        System.out.print(message);
        if (!clavier.hasNextLine()) {
            throw new FinSaisie();
        }
        return clavier.nextLine().trim();
    }

    private String saisirAjout(String message) {
        String valeur = saisir(message);
        if (valeur.equalsIgnoreCase("/annuler")) {
            throw new Annulation();
        }
        return valeur;
    }

    private void ajouter() {
        System.out.println("\nAJOUTER UNE TÂCHE\n");

        try {
            String titre = saisirTitre();
            Priorite priorite = saisirPriorite();
            LocalDate echeance = saisirEcheance();

            // La création attend la validation de tous les champs :
            // une annulation ne crée donc aucune tâche.
            Tache tache = gestion.ajouter(titre, priorite, echeance);
            afficherTacheAjoutee(tache);

        } catch (Annulation e) {
            System.out.println("Ajout annulé. Aucune tâche n’a été ajoutée.");
        } catch (IllegalArgumentException e) {
            LOG.warn("Ajout refusé : données de tâche invalides.");
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private String saisirTitre() {
        String titre;
        while (true) {
            titre = saisirAjout("Titre : ");
            if (!titre.isBlank()) {
                break;
            }
            LOG.warn("Saisie refusée : le titre est obligatoire.");
            System.out.println("Erreur : le titre est obligatoire.");
            System.out.println("Veuillez saisir un titre ou annuler l’ajout avec /annuler.");
        }
        return titre;
    }

    private Priorite saisirPriorite() {
        System.out.println("\nPriorité : Basse, Normale ou Élevée");
        System.out.println("Appuyez sur Entrée pour choisir Normale.");

        while (true) {
            String valeur = saisirAjout("Votre priorité : ");
            try {
                return valeur.isEmpty() ? Priorite.NORMALE : Priorite.lire(valeur);
            } catch (IllegalArgumentException e) {
                LOG.warn("Saisie refusée : priorité invalide lors de l’ajout d’une tâche.");
                System.out.println("Erreur : " + e.getMessage());
                System.out.println("Corrigez la saisie ou tapez /annuler.");
            }
        }
    }

    private LocalDate saisirEcheance() {
        System.out.println("\nÉchéance au format AAAA-MM-JJ");
        System.out.println("Appuyez sur Entrée pour ne pas préciser d’échéance.");

        while (true) {
            String valeur = saisirAjout("Votre échéance : ");
            try {
                return valeur.isEmpty() ? null : Tache.lireDate(valeur);
            } catch (IllegalArgumentException e) {
                LOG.warn("Saisie refusée : échéance invalide lors de l’ajout d’une tâche.");
                System.out.println("Erreur : " + e.getMessage());
                System.out.println("Corrigez la saisie ou tapez /annuler.");
            }
        }
    }

    private void afficherTacheAjoutee(Tache tache) {
        System.out.println("\nTâche ajoutée avec succès.\n");
        System.out.println("Identifiant : " + tache.getId());
        System.out.println("Titre       : " + tache.getTitre());
        System.out.println("Priorité    : " + tache.getPriorite());
        System.out.println("Échéance    : " + tache.formaterEcheance());
        System.out.println("Statut      : " + tache.getStatut());
    }

    private void gererEcheance() {
        System.out.println("\nGÉRER L’ÉCHÉANCE\n");
        Tache tache = choisirTache();
        if (tache == null) {
            return;
        }
        System.out.println("Échéance actuelle : " + tache.formaterEcheance());
        System.out.println("\n1. Définir ou modifier l’échéance\n2. Retirer l’échéance\n0. Annuler\n");
        switch (saisir("Votre action : ")) {
            case "1" -> {
                try {
                    LocalDate date = Tache.lireDate(saisir("Nouvelle échéance (AAAA-MM-JJ) : "));
                    tache.setEcheance(date);
                    System.out.println("\nL’échéance de la tâche " + tache.getId()
                            + " est maintenant : " + date + ".");
                } catch (IllegalArgumentException e) {
                    LOG.warn("Saisie refusée : nouvelle échéance invalide.");
                    System.out.println("\nErreur : " + e.getMessage());
                    System.out.println("L’échéance actuelle est conservée.");
                }
            }
            case "2" -> {
                tache.setEcheance(null);
                System.out.println("\nL’échéance de la tâche " + tache.getId() + " a été retirée.");
            }
            case "0" -> System.out.println("Modification annulée.");
            default -> {
                LOG.warn("Saisie refusée : action de gestion de l’échéance invalide.");
                System.out.println("Erreur : action invalide. L’échéance actuelle est conservée.");
            }
        }
    }

    private void afficherTaches() {
        if (gestion.getTaches().isEmpty()) {
            System.out.println("\nAucune tâche à afficher.");
            return;
        }

        System.out.println("\nLISTE DES TÂCHES\n");

        // La largeur suit le titre le plus long pour conserver des colonnes lisibles.
        int largeur = 55;
        for (Tache tache : gestion.getTaches()) {
            largeur = Math.max(largeur, tache.getTitre().length());
        }

        String format = "%-6s %-" + largeur + "s %-10s %-13s %s%n";

        System.out.printf(format, "ID", "Titre", "Priorité", "Échéance", "Statut");

        for (Tache tache : gestion.getTaches()) {
            System.out.printf(
                    format,
                    tache.getId(),
                    tache.getTitre(),
                    tache.getPriorite(),
                    tache.formaterEcheance(),
                    tache.getStatut()
            );
        }

        System.out.println("\nNombre de tâches : " + gestion.getTaches().size());
    }

    private void modifierPriorite() {
        System.out.println("\nMODIFIER LA PRIORITÉ\n");

        Tache tache = choisirTache();
        if (tache == null) {
            return;
        }

        Priorite ancienne = tache.getPriorite();
        System.out.println("Tâche : " + tache.getTitre());
        System.out.println("Priorité actuelle : " + ancienne);
        System.out.println("Priorités possibles : Basse, Normale ou Élevée.");

        try {
            Priorite nouvelle = Priorite.lire(saisir("Nouvelle priorité : ").trim());
            tache.setPriorite(nouvelle);
            System.out.println("La priorité de la tâche " + tache.getId()
                    + " a été modifiée : " + ancienne + " → " + nouvelle + ".");
        } catch (IllegalArgumentException e) {
            LOG.warn("Saisie refusée : nouvelle priorité invalide.");
            System.out.println("Erreur : " + e.getMessage());
            System.out.println("La priorité actuelle est conservée.");
        }
    }

    private Tache choisirTache() {
        try {
            int id = Integer.parseInt(saisir("Identifiant de la tâche : "));
            if (id <= 0) {
                throw new NumberFormatException();
            }

            Tache tache = gestion.trouver(id);
            if (tache == null) {
                System.out.println("Erreur : identifiant inexistant.");
                LOG.warn("Identifiant de tâche inconnu : {}", id);
            }
            return tache;
        } catch (NumberFormatException e) {
            LOG.warn("Saisie refusée : l’identifiant de tâche doit être un entier positif.");
            System.out.println("Erreur : l'identifiant doit être un entier positif.");
            return null;
        }
    }

    private void terminer() {
        System.out.println("\nMARQUER UNE TÂCHE COMME TERMINÉE\n");

        if (gestion.getTaches().isEmpty()) {
            System.out.println("Aucune tâche à terminer.");
            return;
        }

        Tache tache = choisirTache();
        if (tache == null) {
            return;
        }

        if (tache.estTerminee()) {
            LOG.warn("Action refusée : la tâche {} est déjà terminée.", tache.getId());
            System.out.println("Cette tâche est déjà terminée.");
            return;
        }
        tache.terminer();

        System.out.println("La tâche « " + tache.getTitre()
                + " » est maintenant terminée.");
    }

    private void quitter() {
        System.out.println("\nFermeture de TaskFlow.\nAu revoir !");
    }

    private static class Annulation extends RuntimeException { }

    private static class FinSaisie extends RuntimeException { }
}