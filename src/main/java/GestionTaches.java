import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestionTaches {
    private static final Logger LOG = LoggerFactory.getLogger(GestionTaches.class);

    private final List<Tache> taches;
    private long prochainId;

    public GestionTaches(List<Tache> tachesChargees) {
        taches = new ArrayList<>(tachesChargees);
        prochainId = 1;
        for (Tache tache : taches) {
            prochainId = Math.max(prochainId, (long) tache.getId() + 1);
        }
    }

    public Tache ajouter(String titre, Priorite priorite, LocalDate echeance) {
        if (prochainId > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("aucun nouvel identifiant n’est disponible.");
        }

        // Le compteur distingue les tâches même lorsque leurs titres sont identiques.
        Tache tache = Tache.creerATFaire((int) prochainId, titre, priorite, echeance);
        taches.add(tache);
        prochainId++;
        LOG.info("Tâche {} ajoutée", tache.getId());
        return tache;
    }

    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }

    public Tache trouver(int id) {
        for (Tache tache : taches) {
            if (tache.getId() == id) {
                return tache;
            }
        }
        return null;
    }
}
