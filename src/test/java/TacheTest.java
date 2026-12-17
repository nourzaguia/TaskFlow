import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Tests de la logique d'une tâche")
class TacheTest {
    private Tache tache;

    @BeforeEach
    void preparerTache() {
        tache = Tache.creerATFaire(
                1, "Préparer le rapport", Priorite.NORMALE,
                LocalDate.of(2026, 12, 12));
    }

    @Test
    @DisplayName("Une tâche est créée avec les valeurs attendues")
    void creeUneTache() {
        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Préparer le rapport", tache.getTitre()),
                () -> assertEquals(Priorite.NORMALE, tache.getPriorite()),
                () -> assertEquals(LocalDate.of(2026, 12, 12), tache.getEcheance()),
                () -> assertFalse(tache.estTerminee()));
    }

    @Test
    @DisplayName("Une tâche peut être marquée comme terminée")
    void termineUneTache() {
        tache.terminer();
        assertTrue(tache.estTerminee());
        assertEquals("Terminée", tache.getStatut());
    }

    @Test
    @DisplayName("Une priorité peut être modifiée")
    void modifieLaPriorite() {
        tache.setPriorite(Priorite.ELEVEE);
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Une priorité nulle est refusée")
    void refuseUnePrioriteNulle() {
        assertThrows(IllegalArgumentException.class,
                () -> tache.setPriorite(null));
    }

    @Test
    @DisplayName("Une échéance peut être ajoutée")
    void ajouteUneEcheance() {
        tache.setEcheance(LocalDate.of(2027, 1, 8));
        assertEquals(LocalDate.of(2027, 1, 8), tache.getEcheance());
    }

    @Test
    @DisplayName("Une échéance peut être retirée")
    void retireUneEcheance() {
        tache.setEcheance(null);
        assertFalse(tache.formaterEcheance().equals("2026-12-12"));
        assertEquals("Aucune", tache.formaterEcheance());
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-11, false",
            "2026-12-12, false",
            "2026-12-13, true"
    })
    @DisplayName("La détection du retard utilise les valeurs limite")
    void verifieLaLimiteDuRetard(String dateTexte, boolean attendu) {
        LocalDate aujourdHui = LocalDate.parse(dateTexte);
        assertEquals(attendu,
                tache.estEnRetard(aujourdHui),
                "Retard attendu pour la date " + dateTexte);
    }

    @Test
    @DisplayName("Une tâche terminée n'est jamais en retard")
    void uneTacheTermineeNestPasEnRetard() {
        tache.terminer();
        assertFalse(tache.estEnRetard(LocalDate.of(2027, 1, 1)));
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void uneTacheSansEcheanceNestPasEnRetard() {
        tache.setEcheance(null);
        assertFalse(tache.estEnRetard(LocalDate.of(2027, 1, 1)));
    }

    @Test
    @DisplayName("Une date du jour nulle est refusée")
    void refuseUneDateDuJourNulle() {
        assertThrows(IllegalArgumentException.class,
                () -> tache.estEnRetard(null));
    }

    @Test
    @DisplayName("Une date invalide est refusée")
    void refuseUneDateInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> Tache.lireDate("12-31-2026"));
    }

    @Test
    @DisplayName("Une date impossible est refusée")
    void refuseUneDateImpossible() {
        assertThrows(IllegalArgumentException.class,
                () -> Tache.lireDate("2026-02-30"));
    }
}
