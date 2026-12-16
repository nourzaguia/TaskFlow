import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Export Excel des tâches")
class ExportExcelTest {

    @TempDir
    Path dossierTemporaire;

    private ExportExcel export;
    private Path classeur;

    @BeforeEach
    void preparer() {
        export = new ExportExcel();
        classeur = dossierTemporaire.resolve("taches.xlsx");
    }

    @Test
    @DisplayName("Le classeur exporté contient la ligne d'en-tête")
    void classeurContientLEnTete() throws IOException {
        // Arrange : une liste vide de tâches
        List<Tache> taches = List.of();

        // Act : exporter la liste
        export.exporter(taches, classeur);

        // Assert : le fichier existe et l'en-tête est correct
        assertTrue(Files.exists(classeur));
        try (Workbook lu = ouvrir(classeur)) {
            Row enTete = lu.getSheet("Tâches").getRow(0);
            assertAll(
                    () -> assertEquals("Identifiant", enTete.getCell(0).getStringCellValue()),
                    () -> assertEquals("Titre", enTete.getCell(1).getStringCellValue()),
                    () -> assertEquals("Priorité", enTete.getCell(2).getStringCellValue()),
                    () -> assertEquals("Échéance", enTete.getCell(3).getStringCellValue()),
                    () -> assertEquals("Statut", enTete.getCell(4).getStringCellValue()));
        }
    }

    @Test
    @DisplayName("Une liste vide produit seulement la ligne d'en-tête")
    void listeVideProduitSeulementLEnTete() throws IOException {
        // Arrange
        List<Tache> taches = List.of();

        // Act
        export.exporter(taches, classeur);

        // Assert : la dernière ligne est la ligne d'en-tête
        try (Workbook lu = ouvrir(classeur)) {
            assertEquals(0, lu.getSheet("Tâches").getLastRowNum());
        }
    }

    @Test
    @DisplayName("Chaque tâche est écrite sur une ligne avec ses informations")
    void chaqueTacheEstEcriteSurUneLigne() throws IOException {
        // Arrange : une tâche avec échéance, terminée, et une tâche sans échéance, à faire
        Tache avecEcheance = new Tache(1, "Préparer la démo", Priorite.ELEVEE,
                LocalDate.of(2026, 12, 20), true);
        Tache sansEcheance = new Tache(2, "Relire le rapport", Priorite.NORMALE,
                null, false);

        // Act
        export.exporter(List.of(avecEcheance, sansEcheance), classeur);

        // Assert : les deux lignes reprennent les informations des tâches
        try (Workbook lu = ouvrir(classeur)) {
            Sheet feuille = lu.getSheet("Tâches");
            Row premiere = feuille.getRow(1);
            Row seconde = feuille.getRow(2);
            assertAll(
                    () -> assertEquals(1, (int) premiere.getCell(0).getNumericCellValue()),
                    () -> assertEquals("Préparer la démo", premiere.getCell(1).getStringCellValue()),
                    () -> assertEquals("Élevée", premiere.getCell(2).getStringCellValue()),
                    () -> assertEquals("2026-12-20", premiere.getCell(3).getStringCellValue()),
                    () -> assertEquals("Terminée", premiere.getCell(4).getStringCellValue()),
                    () -> assertEquals(2, (int) seconde.getCell(0).getNumericCellValue()),
                    () -> assertEquals(CellType.BLANK, seconde.getCell(3).getCellType()),
                    () -> assertEquals("À faire", seconde.getCell(4).getStringCellValue()));
        }
    }

    private Workbook ouvrir(Path chemin) throws IOException {
        try (InputStream entree = Files.newInputStream(chemin)) {
            return new XSSFWorkbook(entree);
        }
    }
}