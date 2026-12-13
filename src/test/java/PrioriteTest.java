import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Lecture d'une priorité")
class PrioriteTest {

    @Test
    @DisplayName("Une priorité valide est reconnue sans tenir compte de la casse")
    void prioriteValideEstReconnue() {
        assertEquals(Priorite.NORMALE, Priorite.lire("NORMALE"));
    }

    @Test
    @DisplayName("Une priorité contenant des espaces doit être refusée")
    void prioriteAvecEspacesEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> Priorite.lire("  normale "));
    }

    @Test
    @DisplayName("Une priorité inconnue est refusée")
    void prioriteInconnueEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> Priorite.lire("urgente"));
    }
}