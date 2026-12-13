import java.time.LocalDate;
import java.util.List;

public record ResumeRapports(long aFaire, long terminees, long enRetard) {
    public static ResumeRapports calculer(List<Tache> taches, LocalDate aujourdHui) {
        long aFaire = taches.stream().filter(tache -> !tache.estTerminee()).count();
        long terminees = taches.stream().filter(Tache::estTerminee).count();
        long enRetard = taches.stream()
                .filter(tache -> !tache.estTerminee()
                        && tache.getEcheance() != null
                        && tache.getEcheance().isBefore(aujourdHui))
                .count();
        return new ResumeRapports(aFaire, terminees, enRetard);
    }

    public static String masquerCle(String cle) {
        if (cle == null || cle.isBlank()) {
            return "****";
        }
        int longueur = Math.min(4, cle.length());
        return cle.substring(0, longueur) + "****";
    }
}
