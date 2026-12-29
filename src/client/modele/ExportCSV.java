package client.modele;

import java.io.File;
import java.io.PrintWriter;

import javax.swing.JTable;

// Écrit le contenu d'un tableau dans un fichier CSV (lisible avec Excel).
public class ExportCSV {

    public static void exporter(JTable tableau, File fichier) throws Exception {
        PrintWriter sortie = new PrintWriter(fichier, "UTF-8");
        sortie.print("\uFEFF");   // pour qu'Excel affiche bien les accents

        // Première ligne : le nom des colonnes
        for (int colonne = 0; colonne < tableau.getColumnCount(); colonne++) {
            sortie.print(tableau.getColumnName(colonne) + ";");
        }
        sortie.println();

        // Une ligne du fichier par ligne du tableau
        for (int ligne = 0; ligne < tableau.getRowCount(); ligne++) {
            for (int colonne = 0; colonne < tableau.getColumnCount(); colonne++) {
                String texte = "" + tableau.getValueAt(ligne, colonne);
                texte = texte.replace(";", ",");   // le ; sépare déjà les colonnes
                sortie.print(texte + ";");
            }
            sortie.println();
        }
        sortie.close();
    }
}
