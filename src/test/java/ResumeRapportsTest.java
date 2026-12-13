import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResumeRapportsTest {
    @Test
    void compteLesTachesAFaireTermineesEtEnRetard() {
        Tache aFaire = Tache.creerATFaire(
                1, "À faire en retard", Priorite.NORMALE,
                LocalDate.of(2026, 1, 1));
        Tache terminee = new Tache(
                2, "Terminée en retard", Priorite.BASSE,
                LocalDate.of(2026, 1, 1), true);
        Tache sansRetard = Tache.creerATFaire(
                3, "À venir", Priorite.ELEVEE,
                LocalDate.of(2026, 12, 31));

        ResumeRapports resume = ResumeRapports.calculer(
                List.of(aFaire, terminee, sansRetard),
                LocalDate.of(2026, 2, 1));

        assertEquals(2, resume.aFaire());
        assertEquals(1, resume.terminees());
        assertEquals(1, resume.enRetard());
    }

    @Test
    void masqueTousLesCaracteresApresLesQuatrePremiers() {
        assertEquals("demo****",
                ResumeRapports.masquerCle("demo-cle-secrete"));
    }
}
