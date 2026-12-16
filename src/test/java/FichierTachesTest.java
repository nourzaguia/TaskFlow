import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Tests de la persistance des tâches")
class FichierTachesTest {
    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Un fichier absent charge une liste vide")
    void chargeUneListeVide() throws Exception {
        FichierTaches fichier = new FichierTaches(
                dossierTemporaire.resolve("absent.tsv"));
        assertTrue(fichier.charger().isEmpty());
    }

    @Test
    @DisplayName("Les tâches sont sauvegardées puis rechargées")
    void sauvegardePuisRecharge() throws Exception {
        Path chemin = dossierTemporaire.resolve("taches.tsv");
        FichierTaches fichier = new FichierTaches(chemin);
        Tache aFaire = Tache.creerATFaire(
                1, "Préparer la revue", Priorite.NORMALE,
                LocalDate.of(2026, 12, 20));
        Tache terminee = new Tache(
                2, "Livrer le rapport", Priorite.ELEVEE,
                null, true);

        fichier.sauvegarder(List.of(aFaire, terminee));
        List<Tache> chargees = fichier.charger();

        assertEquals(2, chargees.size());
        assertEquals("Préparer la revue", chargees.get(0).getTitre());
        assertEquals(Priorite.NORMALE, chargees.get(0).getPriorite());
        assertEquals(LocalDate.of(2026, 12, 20),
                chargees.get(0).getEcheance());
        assertTrue(chargees.get(1).estTerminee());
    }

    @Test
    @DisplayName("Une sauvegarde remplace le fichier existant")
    void remplaceLeContenuDuFichier() throws Exception {
        Path chemin = dossierTemporaire.resolve("remplacement.tsv");
        Files.writeString(chemin, "ancien contenu", StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        fichier.sauvegarder(List.of());
        assertEquals("", Files.readString(chemin, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Une ligne avec trop peu de champs est refusée")
    void refuseLeNombreDeChamps() throws Exception {
        Path chemin = dossierTemporaire.resolve("mal-forme.tsv");
        Files.writeString(chemin, "1\tTitre\tNormale",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertThrows(FichierTaches.FormatInvalideException.class,
                fichier::charger);
    }

    @Test
    @DisplayName("Une priorité invalide est refusée lors du chargement")
    void refuseUnePrioriteInvalide() throws Exception {
        Path chemin = dossierTemporaire.resolve("priorite.tsv");
        Files.writeString(chemin,
                "1\tTitre\tUrgente\t2026-12-20\tfalse",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertThrows(FichierTaches.FormatInvalideException.class,
                fichier::charger);
    }

    @Test
    @DisplayName("Un statut invalide est refusé")
    void refuseUnStatutInvalide() throws Exception {
        Path chemin = dossierTemporaire.resolve("statut.tsv");
        Files.writeString(chemin,
                "1\tTitre\tNormale\t2026-12-20\tpeut-etre",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertThrows(FichierTaches.FormatInvalideException.class,
                fichier::charger);
    }

    @Test
    @DisplayName("Un identifiant en double est refusé")
    void refuseLesIdentifiantsEnDouble() throws Exception {
        Path chemin = dossierTemporaire.resolve("doublons.tsv");
        Files.writeString(chemin,
                "1\tPremier\tNormale\t\tfalse\n"
                        + "1\tDeuxième\tBasse\t\ttrue\n",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertThrows(FichierTaches.FormatInvalideException.class,
                fichier::charger);
    }

    @Test
    @DisplayName("Une date invalide est refusée lors du chargement")
    void refuseUneDateInvalide() throws Exception {
        Path chemin = dossierTemporaire.resolve("date.tsv");
        Files.writeString(chemin,
                "1\tTitre\tNormale\t2026-02-30\tfalse",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertThrows(FichierTaches.FormatInvalideException.class,
                fichier::charger);
    }

    @Test
    @DisplayName("Une échéance vide est rechargée sans échéance")
    void rechargeUneEcheanceVide() throws Exception {
        Path chemin = dossierTemporaire.resolve("sans-echeance.tsv");
        Files.writeString(chemin,
                "1\tTitre\tBasse\t\tfalse",
                StandardCharsets.UTF_8);
        FichierTaches fichier = new FichierTaches(chemin);
        assertEquals(1, fichier.charger().getFirst().getId());
        assertEquals(null, fichier.charger().getFirst().getEcheance());
    }
}
