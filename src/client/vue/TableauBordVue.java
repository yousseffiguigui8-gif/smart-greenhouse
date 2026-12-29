package client.vue;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import common.Alerte;
import common.Mesure;
import common.Serre;

// Onglet 1 : la liste des serres avec leur état et leur dernière mesure.
public class TableauBordVue extends JPanel {

    private JTextField champRecherche = new JTextField(12);
    private JComboBox<String> choixEtat = new JComboBox<String>();
    private JButton boutonRechercher = new JButton("Rechercher");
    private DefaultTableModel donnees = new DefaultTableModel();
    private JTable tableau = new JTable(donnees);

    public TableauBordVue() {
        setLayout(new BorderLayout());

        choixEtat.addItem("TOUS");
        choixEtat.addItem("ACTIVE");
        choixEtat.addItem("EN_ALERTE");
        choixEtat.addItem("INACTIVE");

        JPanel haut = new JPanel();
        haut.add(new JLabel("Identifiant ou site"));
        haut.add(champRecherche);
        haut.add(new JLabel("État"));
        haut.add(choixEtat);
        haut.add(boutonRechercher);

        donnees.addColumn("Identifiant");
        donnees.addColumn("Nom");
        donnees.addColumn("Site");
        donnees.addColumn("État");
        donnees.addColumn("Température (°C)");
        donnees.addColumn("Humidité air (%)");
        donnees.addColumn("Humidité sol (%)");
        donnees.addColumn("Dernière mesure");

        tableau.setDefaultEditor(Object.class, null);   // cases non modifiables
        tableau.getColumn("État").setCellRenderer(new CouleurEtat());

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau), BorderLayout.CENTER);
    }

    // dernieresMesures.get(i) est la dernière mesure de la serre serres.get(i)
    public void afficher(List<Serre> serres, List<Mesure> dernieresMesures, List<Alerte> alertes) {
        donnees.setRowCount(0);   // vide le tableau

        for (int i = 0; i < serres.size(); i++) {
            Serre serre = serres.get(i);
            Mesure mesure = dernieresMesures.get(i);
            String etat = calculerEtat(serre, alertes);

            if (correspondAuxFiltres(serre, etat)) {
                if (mesure == null) {
                    donnees.addRow(new Object[] { serre.getId(), serre.getNom(), serre.getSite(),
                            etat, "-", "-", "-", "-" });
                } else {
                    donnees.addRow(new Object[] { serre.getId(), serre.getNom(), serre.getSite(),
                            etat, mesure.getTemperature(), mesure.getHumiditeAir(),
                            mesure.getHumiditeSol(), mesure.getTimestamp() });
                }
            }
        }
    }

    // On vérifie les alertes ouvertes : une serre peut en avoir plusieurs en même temps
    private String calculerEtat(Serre serre, List<Alerte> alertes) {
        if (serre.getEtat().equals("INACTIVE")) {
            return "INACTIVE";
        }
        for (Alerte alerte : alertes) {
            if (alerte.getSerreId().equals(serre.getId()) && alerte.isResolue() == false) {
                return "EN_ALERTE";
            }
        }
        return "ACTIVE";
    }

    private boolean correspondAuxFiltres(Serre serre, String etat) {
        String recherche = champRecherche.getText().toLowerCase();
        String etatChoisi = (String) choixEtat.getSelectedItem();

        boolean texteOk = serre.getId().toLowerCase().contains(recherche)
                || serre.getSite().toLowerCase().contains(recherche);
        boolean etatOk = etatChoisi.equals("TOUS") || etatChoisi.equals(etat);
        return texteOk && etatOk;
    }

    public JButton getBoutonRechercher() {
        return boutonRechercher;
    }
}
