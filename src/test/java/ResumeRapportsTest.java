import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Résumé envoyé au service de rapports")
class ResumeRapportsTest {

    @Test
    @DisplayName("Le résumé compte les tâches à faire, terminées et en retard")
    void compteLesTachesAFaireTermineesEtEnRetard() {
        // Arrange : une tâche à faire en retard, une terminée, une à venir
        Tache aFaireEnRetard = new Tache(1, "À faire en retard", Priorite.NORMALE,
                LocalDate.of(2026, 1, 1), false);
        Tache terminee = new Tache(2, "Terminée", Priorite.BASSE,
                LocalDate.of(2026, 1, 1), true);
        Tache aVenir = new Tache(3, "À venir", Priorite.ELEVEE,
                LocalDate.of(2026, 12, 31), false);

        // Act
        ResumeRapports resume = ResumeRapports.calculer(
                List.of(aFaireEnRetard, terminee, aVenir), LocalDate.of(2026, 2, 1));

        // Assert
        assertAll(
                () -> assertEquals(2, resume.aFaire()),
                () -> assertEquals(1, resume.terminees()),
                () -> assertEquals(1, resume.enRetard()));
    }

    @Test
    @DisplayName("Une liste vide donne un résumé à zéro")
    void listeVideDonneUnResumeAZero() {
        ResumeRapports resume = ResumeRapports.calculer(List.of(), LocalDate.of(2026, 2, 1));

        assertAll(
                () -> assertEquals(0, resume.aFaire()),
                () -> assertEquals(0, resume.terminees()),
                () -> assertEquals(0, resume.enRetard()));
    }

    @Test
    @DisplayName("La clé est masquée après ses quatre premiers caractères")
    void cleMasqueeApresQuatreCaracteres() {
        assertEquals("secr****", ResumeRapports.masquerCle("secret123"));
    }

    @Test
    @DisplayName("Une clé de moins de quatre caractères est gardée, suivie de ****")
    void cleCourteEstSuivieDeQuatreEtoiles() {
        assertEquals("ab****", ResumeRapports.masquerCle("ab"));
    }
}