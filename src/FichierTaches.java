import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FichierTaches {

    private static final String SEPARATEUR = "\t";

    private static final int NOMBRE_CHAMPS = 5;
    private static final int INDEX_ID = 0;
    private static final int INDEX_TITRE = 1;
    private static final int INDEX_PRIORITE = 2;
    private static final int INDEX_ECHEANCE = 3;
    private static final int INDEX_STATUT = 4;

    public static class FormatInvalideException extends IOException {
        public FormatInvalideException(String message) {
            super(message);
        }

        public FormatInvalideException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private final Path chemin;

    public FichierTaches(Path chemin) {
        this.chemin = chemin;
    }

    public void sauvegarder(List<Tache> taches) throws IOException {
        Path dossier = chemin.getParent();

        if (dossier != null) {
            Files.createDirectories(dossier);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                chemin, StandardCharsets.UTF_8)) {

            for (Tache tache : taches) {
                writer.write(
                    tache.getId() + SEPARATEUR
                    + tache.getTitre() + SEPARATEUR
                    + tache.getPriorite() + SEPARATEUR
                    + (tache.getEcheance() == null ? "" : tache.getEcheance().toString()) + SEPARATEUR
                    + tache.estTerminee()
                );

                writer.newLine();
            }
        }
    }

    public List<Tache> charger() throws IOException {
        List<Tache> taches = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();

        // Si le fichier n'existe pas, on démarre avec une liste vide.
        if (Files.notExists(chemin)) {
            return taches;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                chemin, StandardCharsets.UTF_8)) {

            String ligne;

            while ((ligne = reader.readLine()) != null) {
                taches.add(convertirLigne(ligne, ids));
            }
        }

        return taches;
    }

    private Tache convertirLigne(String ligne, Set<Integer> ids)
            throws FormatInvalideException {

        String[] champs = ligne.split(SEPARATEUR, -1);

        if (champs.length != NOMBRE_CHAMPS) {
            throw new FormatInvalideException("Nombre de champs invalide.");
        }

        try {
            int id = Integer.parseInt(champs[INDEX_ID]);
            String titre = champs[INDEX_TITRE];
            Priorite priorite = Priorite.lire(champs[INDEX_PRIORITE]);

            LocalDate echeance = champs[INDEX_ECHEANCE].isEmpty()
                    ? null
                    : Tache.lireDate(champs[INDEX_ECHEANCE]);

            if (!champs[INDEX_STATUT].equals("true") && !champs[INDEX_STATUT].equals("false")) {
                throw new IllegalArgumentException("Statut invalide.");
            }

            boolean terminee = Boolean.parseBoolean(champs[INDEX_STATUT]);

            if (!ids.add(id)) {
                throw new IllegalArgumentException("Identifiant en double.");
            }

            return new Tache(id, titre, priorite, echeance, terminee);

        } catch (IllegalArgumentException e) {
            throw new FormatInvalideException("Données de tâche invalides.", e);
        }
    }
}
