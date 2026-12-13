import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            ConfigurationTaches configuration =
                    new ConfigurationTaches(System.getenv(), args);
            LOG.info("Démarrage de TaskFlow");
            new InterfaceConsole(configuration).executer();
            LOG.info("Arrêt de TaskFlow");
        } catch (ConfigurationTaches.ConfigurationException e) {
            LOG.error("Configuration invalide : {}", e.getMessage());
            System.out.println("Erreur de configuration : " + e.getMessage());
        }
    }
}
