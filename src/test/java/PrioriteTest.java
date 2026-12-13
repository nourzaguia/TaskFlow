import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Lecture d'une priorité")
class PrioriteTest {

    @Test
    @DisplayName("Une priorité est reconnue sans tenir compte de la casse ni des espaces")
    void prioriteReconnueSansCasseNiEspaces() {
        // Arrange : préparer le texte saisi
        String texte = "  normale ";

        // Act : appeler la méthode testée
        Priorite priorite = Priorite.lire(texte);

        // Assert : vérifier le résultat attendu
        assertEquals(Priorite.NORMALE, priorite);
    }

    @Test
    @DisplayName("Une priorité inconnue est refusée")
    void prioriteInconnueEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> Priorite.lire("urgente"));
    }
}