import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// Écrit la liste des tâches dans un classeur Excel (.xlsx).
public class ExportExcel {

    private static final String NOM_FEUILLE = "Tâches";

    private static final String[] EN_TETES = {
        "Identifiant", "Titre", "Priorité", "Échéance", "Statut"
    };

    private static final int LIGNE_EN_TETE = 0;
    private static final int COLONNE_ID = 0;
    private static final int COLONNE_TITRE = 1;
    private static final int COLONNE_PRIORITE = 2;
    private static final int COLONNE_ECHEANCE = 3;
    private static final int COLONNE_STATUT = 4;

    public void exporter(List<Tache> taches, Path chemin) throws IOException {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet(NOM_FEUILLE);
            ecrireEnTete(feuille);

            int numeroLigne = LIGNE_EN_TETE + 1;
            for (Tache tache : taches) {
                ecrireTache(feuille.createRow(numeroLigne), tache);
                numeroLigne++;
            }

            try (OutputStream sortie = Files.newOutputStream(chemin)) {
                classeur.write(sortie);
            }
        }
    }

    private void ecrireEnTete(Sheet feuille) {
        Row ligne = feuille.createRow(LIGNE_EN_TETE);
        for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
            ligne.createCell(colonne).setCellValue(EN_TETES[colonne]);
        }
    }

    private void ecrireTache(Row ligne, Tache tache) {
        ligne.createCell(COLONNE_ID).setCellValue(tache.getId());
        ligne.createCell(COLONNE_TITRE).setCellValue(tache.getTitre());
        ligne.createCell(COLONNE_PRIORITE).setCellValue(tache.getPriorite().toString());

        // Une tâche sans échéance produit une cellule vide.
        ligne.createCell(COLONNE_ECHEANCE);
        if (tache.getEcheance() != null) {
            ligne.getCell(COLONNE_ECHEANCE).setCellValue(tache.getEcheance().toString());
        }

        ligne.createCell(COLONNE_STATUT).setCellValue(tache.getStatut());
    }
}