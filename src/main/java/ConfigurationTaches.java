import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class ConfigurationTaches {
    private static final Set<String> ENVIRONNEMENTS =
            Set.of("dev", "test", "prod");

    private final Properties valeurs = new Properties();
    private String environnement;

    public ConfigurationTaches(Map<String, String> variablesEnvironnement,
                               String[] arguments) throws ConfigurationException {
        charger("application.properties");

        String environnement = lireParametre(
                "APP_ENV", "APP_ENV", variablesEnvironnement, arguments);
        if (environnement == null || environnement.isBlank()) {
            environnement = "dev";
        }
        environnement = environnement.trim().toLowerCase(Locale.ROOT);

        if (!ENVIRONNEMENTS.contains(environnement)) {
            throw new ConfigurationException(
                    "APP_ENV désigne un environnement inconnu : "
                    + environnement + ". Définissez APP_ENV avec dev, test ou prod.");
        }

        this.environnement = environnement;
        charger("application-" + environnement + ".properties");
        for (String cle : new String[] {
                "taskflow.donnees",
                "taskflow.exports",
                "rapports.url",
                "rapports.cle"
        }) {
            String valeur = lireParametre(cle, variableEnvironnement(cle),
                    variablesEnvironnement, arguments);
            if (valeur != null) {
                valeurs.setProperty(cle, valeur);
            }
        }

        String secret = valeur("rapports.cle");
        if (secret == null || secret.isBlank()) {
            throw new ConfigurationException(
                    "RAPPORTS_CLE est absent ou vide. Définissez RAPPORTS_CLE.");
        }
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String getDonnees() {
        return valeur("taskflow.donnees");
    }

    public String getExports() {
        return valeur("taskflow.exports");
    }

    public String getRapportsUrl() {
        return valeur("rapports.url");
    }

    public String getRapportsCle() {
        return valeur("rapports.cle");
    }

    public String valeur(String cle) {
        String valeur = valeurs.getProperty(cle);
        return valeur == null || valeur.isBlank() ? null : valeur;
    }

    private String lireValeurDirecte(String cle) {
        return valeurs.getProperty(cle);
    }

    private void charger(String ressource) throws ConfigurationException {
        try (InputStream flux = ConfigurationTaches.class
                .getClassLoader()
                .getResourceAsStream(ressource)) {
            if (flux != null) {
                valeurs.load(flux);
            } else if (!"application.properties".equals(ressource)) {
                throw new ConfigurationException(
                        "Fichier de configuration inconnu : " + ressource);
            }
        } catch (IOException e) {
            throw new ConfigurationException(
                    "Impossible de lire " + ressource + ".", e);
        }
    }

    private String lireParametre(String cleSysteme, String cleEnv,
                                 Map<String, String> env, String[] arguments) {
        if (arguments != null) {
            for (String argument : arguments) {
                if (argument.equals("-D" + cleSysteme + "=")
                        || argument.startsWith("-D" + cleSysteme + "=")) {
                    String prefixe = "-D" + cleSysteme + "=";
                    String valeur = argument.substring(prefixe.length());
                    if (!valeur.isEmpty()) {
                        return valeur;
                    }
                }
                if (argument.startsWith("--" + cleSysteme + "=")) {
                    return argument.substring(("--" + cleSysteme + "=").length());
                }
            }
        }

        String systeme = System.getProperty(cleSysteme);
        if (systeme != null && !systeme.isBlank()) {
            return systeme;
        }

        if (env != null) {
            String envValeur = env.get(cleEnv);
            if (envValeur != null && !envValeur.isBlank()) {
                return envValeur;
            }
        }

        return null;
    }

    private String variableEnvironnement(String cle) {
        return switch (cle) {
            case "taskflow.donnees" -> "TASKFLOW_DONNEES";
            case "taskflow.exports" -> "TASKFLOW_EXPORTS";
            case "rapports.url" -> "RAPPORTS_URL";
            case "rapports.cle" -> "RAPPORTS_CLE";
            default -> cle;
        };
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
