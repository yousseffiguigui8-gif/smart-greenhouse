package client.vue;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

// Colorie une case de la colonne "État" selon son texte.
public class CouleurEtat extends DefaultTableCellRenderer {

    public Component getTableCellRendererComponent(JTable tableau, Object valeur,
            boolean selectionnee, boolean focus, int ligne, int colonne) {

        // Swing prépare la case normalement, puis on change seulement la couleur de fond
        super.getTableCellRendererComponent(tableau, valeur, selectionnee, focus, ligne, colonne);

        if (valeur.equals("EN_ALERTE") || valeur.equals("OUVERTE") || valeur.equals("CREEE")) {
            setBackground(Color.PINK);
        } else if (valeur.equals("INACTIVE")) {
            setBackground(Color.LIGHT_GRAY);
        } else if (valeur.equals("AFFECTEE") || valeur.equals("EN_COURS")) {
            setBackground(Color.YELLOW);
        } else {
            setBackground(Color.GREEN);
        }
        setForeground(Color.BLACK);
        return this;
    }
}
