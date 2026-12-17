import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la configuration par environnement")
class ConfigurationTachesTest {

    private static final Properties AUCUN_PARAMETRE = new Properties();

    @Test
    @DisplayName("L'environnement dev est utilisé par défaut")
    void environnementParDefaut() throws Exception {
        // Arrange : seulement la clé, sans APP_ENV
        Map<String, String> variables = Map.of("RAPPORTS_CLE", "secret123");

        // Act
        ConfigurationTaches configuration =
                new ConfigurationTaches(variables, AUCUN_PARAMETRE);

        // Assert
        assertEquals("dev", configuration.getEnvironnement());
        assertEquals("data/taches.tsv", configuration.getDonnees());
        assertEquals("exports", configuration.getExports());
    }

    @Test
    @DisplayName("Le fichier d'environnement remplace la valeur de base")
    void fichierEnvironnementRemplaceLaBase() throws Exception {
        Map<String, String> variables = Map.of(
                "APP_ENV", "prod",
                "RAPPORTS_CLE", "secret123");

        ConfigurationTaches configuration =
                new ConfigurationTaches(variables, AUCUN_PARAMETRE);

        assertEquals("https://rapports.example.invalid/prod",
                configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Une variable d'environnement l'emporte sur les fichiers")
    void variableLEmporteSurLesFichiers() throws Exception {
        Map<String, String> variables = Map.of(
                "APP_ENV", "test",
                "RAPPORTS_URL", "https://variable.example",
                "RAPPORTS_CLE", "secret123");

        ConfigurationTaches configuration =
                new ConfigurationTaches(variables, AUCUN_PARAMETRE);

        assertEquals("https://variable.example", configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Un paramètre -D l'emporte sur une variable d'environnement")
    void parametreLEmporteSurLaVariable() throws Exception {
        Map<String, String> variables = Map.of(
                "RAPPORTS_URL", "https://variable.example",
                "RAPPORTS_CLE", "secret123");
        Properties parametres = new Properties();
        parametres.setProperty("rapports.url", "https://parametre.example");

        ConfigurationTaches configuration =
                new ConfigurationTaches(variables, parametres);

        assertEquals("https://parametre.example", configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Un secret absent est refusé")
    void secretAbsentRefuse() {
        Map<String, String> variables = Map.of("APP_ENV", "dev");

        assertThrows(ConfigurationTaches.ConfigurationException.class,
                () -> new ConfigurationTaches(variables, AUCUN_PARAMETRE));
    }

    @Test
    @DisplayName("Un environnement inconnu est refusé")
    void environnementInconnuRefuse() {
        Map<String, String> variables = Map.of(
                "APP_ENV", "staging",
                "RAPPORTS_CLE", "secret123");

        assertThrows(ConfigurationTaches.ConfigurationException.class,
                () -> new ConfigurationTaches(variables, AUCUN_PARAMETRE));
    }
}