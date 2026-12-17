import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class ConfigurationTaches {

    private static final Set<String> ENVIRONNEMENTS = Set.of("dev", "test", "prod");

    private final Map<String, String> variables;
    private final Properties parametres;
    private final Properties fichiers = new Properties();
    private final String environnement;

    public ConfigurationTaches(Map<String, String> variables, Properties parametres)
            throws ConfigurationException {
        this.variables = variables;
        this.parametres = parametres;
        charger("application.properties");

        String env = lire("app.env");
        env = (env == null) ? "dev" : env.trim().toLowerCase(Locale.ROOT);
        if (!ENVIRONNEMENTS.contains(env)) {
            throw new ConfigurationException(
                    "APP_ENV désigne un environnement inconnu : "
                    + env + ". Définissez APP_ENV avec dev, test ou prod.");
        }
        this.environnement = env;
        charger("application-" + environnement + ".properties");

        if (lire("rapports.cle") == null) {
            throw new ConfigurationException(
                    "RAPPORTS_CLE est absent ou vide. Définissez RAPPORTS_CLE.");
        }
    }

    public static ConfigurationTaches depuisLeSysteme() throws ConfigurationException {
        return new ConfigurationTaches(System.getenv(), System.getProperties());
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String getDonnees() {
        return lire("taskflow.donnees");
    }

    public String getExports() {
        return lire("taskflow.exports");
    }

    public String getRapportsUrl() {
        return lire("rapports.url");
    }

    public String getRapportsCle() {
        return lire("rapports.cle");
    }

    // Ordre de priorité : paramètre -D, variable d'environnement, fichiers.
    public String lire(String cle) {
        String parametre = parametres.getProperty(cle);
        if (estDefinie(parametre)) {
            return parametre;
        }
        String variable = variables.get(nomDeVariable(cle));
        if (estDefinie(variable)) {
            return variable;
        }
        String fichier = fichiers.getProperty(cle);
        return estDefinie(fichier) ? fichier : null;
    }

    static String nomDeVariable(String cle) {
        return cle.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    private static boolean estDefinie(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    private void charger(String ressource) throws ConfigurationException {
        try (InputStream flux = ConfigurationTaches.class
                .getClassLoader()
                .getResourceAsStream(ressource)) {
            if (flux == null) {
                throw new ConfigurationException(
                        "Fichier de configuration introuvable : " + ressource);
            }
            fichiers.load(flux);
        } catch (IOException e) {
            throw new ConfigurationException(
                    "Impossible de lire " + ressource + ".", e);
        }
    }

    public static class ConfigurationException extends Exception {
        public ConfigurationException(String message) {
            super(message);
        }

        public ConfigurationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}