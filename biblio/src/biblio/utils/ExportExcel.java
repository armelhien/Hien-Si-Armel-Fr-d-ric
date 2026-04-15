/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biblio.utils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
  * UTILITAIRE EXPORT EXCEL
 * Exporte n'importe quel JTable vers un fichier Excel (.xlsx).
 * Réutilisable pour Livres, Adhérents et Emprunts.
 */
public class ExportExcel {
    /**
     * Exporte les données d'un JTable vers Excel.
     * @param tableModel  Le modèle du tableau à exporter
     * @param titre       Le titre de la feuille (ex: "Liste des Livres")
     * @param colonnes    Les indices des colonnes à exporter (ex: {1,2,3,4,5,6,7} pour ignorer la col 0 = ID)
     * @param parent      Le composant parent pour le JFileChooser
     */
    
 public static void exporter(DefaultTableModel tableModel, String titre, int [] colonnes,
         java.awt.Component parent){
     //Choisir l'emplacement de sauvegarde
     JFileChooser fileChooser = new JFileChooser();
     fileChooser.setDialogTitle("Enregistrer le fichier Excel");
     
     //Nom par défaut avec date et heure
     String dateHeure = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
     String nomFichier = titre.replace(" ", "_") + "_" + dateHeure + ".xls";
     fileChooser.setSelectedFile(new File(nomFichier));
     fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichier Excel(*.xlsx)", "xlsx"));
     
     int choix = fileChooser.showSaveDialog(parent);
     if(choix != JFileChooser.APPROVE_OPTION) return;       //Annuler
     
     File file = fileChooser.getSelectedFile();
      // Ajouter .xlsx si l'utilisateur ne l'a pas mis
      if(!file.getName().endsWith("xlsx")){
          file = new File(file.getAbsolutePath() + ".xlsx");
      }
     
     //Créer le fichier Excel
     try(XSSFWorkbook workbook = new XSSFWorkbook()){
         XSSFSheet sheet = workbook.createSheet(titre);
         //STYLES
         //Style titre
         XSSFCellStyle styleTitre = workbook.createCellStyle();
         XSSFFont fontTitre = workbook.createFont();
         fontTitre.setBold(true);
         fontTitre.setFontHeightInPoints((short) 14);
         fontTitre.setColor(IndexedColors.WHITE.getIndex());
         styleTitre.setFont(fontTitre);
         styleTitre.setFillForegroundColor(new XSSFColor(new byte[]{(byte)26, (byte)41, (byte)64}, null));
         styleTitre.setFillPattern(FillPatternType.SOLID_FOREGROUND);
         styleTitre.setAlignment(HorizontalAlignment.CENTER);
         styleTitre.setVerticalAlignment(VerticalAlignment.CENTER);
         
         //Stylr entête colonnes
         XSSFCellStyle styleEntete = workbook.createCellStyle();
         XSSFFont fontEntete = workbook.createFont();
         fontEntete.setBold(true);
         fontEntete.setColor(IndexedColors.WHITE.getIndex());
         styleEntete.setFont(fontEntete);
         styleEntete.setFillForegroundColor(new XSSFColor(new byte[]{(byte)26, (byte)115, (byte)232}, null));
         styleEntete.setFillPattern(FillPatternType.SOLID_FOREGROUND);
         styleEntete.setAlignment(HorizontalAlignment.CENTER);
         styleEntete.setBorderBottom(BorderStyle.THIN);
         styleEntete.setBorderTop(BorderStyle.THIN);
         styleEntete.setBorderLeft(BorderStyle.THIN);
         styleEntete.setBorderRight(BorderStyle.THIN);
        
         //Style données normales
         XSSFCellStyle styleDonnee = workbook.createCellStyle();
         styleDonnee.setBorderBottom(BorderStyle.THIN);
         styleDonnee.setBorderTop(BorderStyle.THIN);
         styleDonnee.setBorderLeft(BorderStyle.THIN);
         styleDonnee.setBorderRight(BorderStyle.THIN);
         
         //Style données alternées (gris claire)
         XSSFCellStyle styleDonneeAT = workbook.createCellStyle();
         styleDonneeAT.cloneStyleFrom(styleDonnee);
         styleDonneeAT.setFillForegroundColor(new XSSFColor(new byte[]{(byte)240, (byte)242, (byte)245}, null));
         styleDonneeAT.setFillPattern(FillPatternType.SOLID_FOREGROUND);
         
         //Ligne Titre
         Row rowTitre = sheet.createRow(0);
         rowTitre.setHeight((short) 800);
         Cell cellTitre = rowTitre.createCell(0);
         cellTitre.setCellValue(titre);
         cellTitre.setCellStyle(styleTitre);
         //Fusionner les cellules du titre sur toutes la largeur
         sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, colonnes.length - 1));
         
        //Ligne date export 
        Row rowDate = sheet.createRow(1);
        Cell cellDate = rowDate.createCell(0);
        cellDate.setCellValue("EXporté le : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")));
        XSSFCellStyle styleDate = workbook.createCellStyle();
        XSSFFont fontDate = workbook.createFont();
        fontDate.setItalic(true);
        fontDate.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        styleDate.setFont(fontDate);
        cellDate.setCellStyle(styleDate);
         
        //Ligne vide
        sheet.createRow(2);
        
        //Ligne entête
        Row rowEntete = sheet.createRow(3);
        rowEntete.setHeight((short) 600);
        for(int i = 0; i < colonnes.length; i++){
            Cell cell = rowEntete.createCell(i);
            cell.setCellValue(tableModel.getColumnName(colonnes[i]));
            cell.setCellStyle(styleDate);
        } 
         
         //Ligne de données
         int nblignes = tableModel.getRowCount();
         for(int row = 0; row < nblignes; row++){
             Row rowData = sheet.createRow(row + 4);
             rowData.setHeight((short) 500);
             XSSFCellStyle styleActuelle = (row % 2 == 0) ? styleDonnee : styleDonneeAT;
             
             for(int col = 0; col < colonnes.length; col++){
                 Cell cell = rowData.createCell(col);
                 Object valeur = tableModel.getValueAt(row, colonnes[col]);
                 cell.setCellValue(valeur != null ? valeur.toString() : "");
                 cell.setCellStyle(styleDate);
             }   
         }
         
         //Ajuster la largeur dss colonnes
         for(int i = 0; i < colonnes.length; i++){
             sheet.autoSizeColumn(i);
             //Ajouter un peu d'espace 
             sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);            
         }
         
         //Sauvegarde
         try(FileOutputStream fos = new FileOutputStream(file)){
             workbook.write(fos);
         }
         
         //Succès
         int ouvrirChoix = JOptionPane.showConfirmDialog(parent, "Fichier exporté avec succès !\n" + file.getAbsolutePath() +
                 "\n\nVoulez-vous ouvrir le fichier maintenant ?", "Export réussi", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
         
         //Ouvrir le fichier si l'utilisateur le souhaite
         if(ouvrirChoix == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()){
             Desktop.getDesktop().open(file);
         }
               
     }catch(Exception e){
        JOptionPane.showConfirmDialog(parent, "Erreur lors de l'export :" + e.getLocalizedMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
         System.err.println("Erreur export Excel :" + e.getMessage());
     }   
   }         
}
