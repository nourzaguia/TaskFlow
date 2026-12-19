import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la gestion des tâches")
class GestionTachesTest {
    private GestionTaches gestion;

    @BeforeEach
    void initialiserGestion() {
        gestion = new GestionTaches(new ArrayList<>());
    }

    @Test
    @DisplayName("Ajouter une tâche attribue l'identifiant 1")
    void ajouteLaPremiereTache() {
        Tache tache = gestion.ajouter(
                "Première tâche", Priorite.BASSE, null);
        assertEquals(1, tache.getId());
    }

    @Test
    @DisplayName("Les identifiants ajoutés sont incrémentés")
    void incrementeLesIdentifiants() {
        gestion.ajouter("Tâche 1", Priorite.BASSE, null);
        Tache seconde = gestion.ajouter("Tâche 2", Priorite.NORMALE, null);
        assertEquals(2, seconde.getId());
    }

    @Test
    @DisplayName("Les tâches initialement chargées déterminent le prochain identifiant")
    void continueApresLesTachesChargees() {
        Tache chargee = Tache.creerATFaire(
                7, "Chargée", Priorite.NORMALE, null);
        GestionTaches gestionChargee =
                new GestionTaches(List.of(chargee));
        Tache ajoutee = gestionChargee.ajouter(
                "Nouvelle", Priorite.ELEVEE, null);
        assertEquals(8, ajoutee.getId());
    }

    @Test
    @DisplayName("Trouver une tâche existante la retourne")
    void trouveUneTacheExistante() {
        Tache ajout = gestion.ajouter("Tâche trouvée", Priorite.NORMALE, null);
        assertEquals(ajout, gestion.trouver(ajout.getId()));
    }

    @Test
    @DisplayName("Trouver un identifiant inconnu retourne null")
    void refuseUnIdentifiantInconnu() {
        assertNull(gestion.trouver(999));
    }

    @Test
    @DisplayName("Ajouter une tâche avec un titre vide est refusé")
    void refuseLeTitreVide() {
        assertThrows(IllegalArgumentException.class,
                () -> gestion.ajouter(" ", Priorite.NORMALE, null));
    }

    @Test
    @DisplayName("Ajouter une tâche avec une priorité nulle est refusé")
    void refuseLaPrioriteNulle() {
        assertThrows(IllegalArgumentException.class,
                () -> gestion.ajouter("Titre", null, null));
    }

    @Test
    @DisplayName("La liste exposée ne peut pas être modifiée directement")
    void protegeLaListeInterne() {
        gestion.ajouter("Non modifiable", Priorite.BASSE, null);
        assertThrows(UnsupportedOperationException.class,
                () -> gestion.getTaches().clear());
    }

    @Test
    @DisplayName("Une tâche peut avoir une échéance")
    void ajouteUneTacheAvecEcheance() {
        Tache tache = gestion.ajouter(
                "Avec échéance", Priorite.ELEVEE,
                LocalDate.of(2026, 12, 20));
        assertEquals(LocalDate.of(2026, 12, 20),
                tache.getEcheance());
    }
}
