import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la configuration par environnement")
class ConfigurationTachesTest {
    @Test
    @DisplayName("L'environnement dev est utilisé par défaut")
    void environnementParDefaut() throws Exception {
        ConfigurationTaches configuration =
                new ConfigurationTaches(
                        Map.of("RAPPORTS_CLE", "secret123"),
                        new String[0]);

        assertEquals("dev", configuration.getEnvironnement());
        assertEquals("data/taches.tsv", configuration.getDonnees());
        assertEquals("exports", configuration.getExports());
    }

    @Test
    @DisplayName("Le fichier d'environnement remplace la valeur de base")
    void fichierEnvironnementRemplaceLaBase() throws Exception {
        ConfigurationTaches configuration =
                new ConfigurationTaches(
                        Map.of(
                                "APP_ENV", "prod",
                                "RAPPORTS_CLE", "secret123"),
                        new String[0]);

        assertEquals("https://rapports.example.invalid/prod",
                configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Le paramètre le plus prioritaire remplace l'environnement")
    void ordreDePriorite() throws Exception {
        ConfigurationTaches configuration =
                new ConfigurationTaches(
                        Map.of(
                                "APP_ENV", "test",
                                "RAPPORTS_URL", "https://env.example",
                                "RAPPORTS_CLE", "env-secret"),
                        new String[] {
                                "-Drapports.url=https://parametre.example",
                                "-Drapports.cle=parametre-secret"
                        });

        assertEquals("https://parametre.example",
                configuration.getRapportsUrl());
        assertEquals("parametre-secret",
                configuration.getRapportsCle());
    }

    @Test
    @DisplayName("Un secret absent est refusé")
    void secretAbsentRefuse() {
        assertThrows(
                ConfigurationTaches.ConfigurationException.class,
                () -> new ConfigurationTaches(
                        Map.of("APP_ENV", "dev"),
                        new String[0]));
    }

    @Test
    @DisplayName("Un environnement inconnu est refusé")
    void environnementInconnuRefuse() {
        assertThrows(
                ConfigurationTaches.ConfigurationException.class,
                () -> new ConfigurationTaches(
                        Map.of(
                                "APP_ENV", "staging",
                                "RAPPORTS_CLE", "secret123"),
                        new String[0]));
    }
}
