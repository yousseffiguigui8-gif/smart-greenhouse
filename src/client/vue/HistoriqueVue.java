package client.vue;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import client.modele.Statistiques;
import common.Mesure;
import common.Serre;

// Onglet 3 : les mesures d'une serre et leurs statistiques.
public class HistoriqueVue extends JPanel {

    private JComboBox<String> choixSerre = new JComboBox<String>();
    private JButton boutonAfficher = new JButton("Afficher");
    private JButton boutonExporter = new JButton("Exporter les mesures en CSV");
    private JLabel statTemperature = new JLabel("  Température :");
    private JLabel statAir = new JLabel("  Humidité de l'air :");
    private JLabel statSol = new JLabel("  Humidité du sol :");
    private DefaultTableModel donnees = new DefaultTableModel();
    private JTable tableau = new JTable(donnees);

    public HistoriqueVue() {
        setLayout(new BorderLayout());

        JPanel choix = new JPanel();
        choix.add(new JLabel("Serre"));
        choix.add(choixSerre);
        choix.add(boutonAfficher);
        choix.add(boutonExporter);

        JPanel haut = new JPanel(new GridLayout(4, 1));
        haut.add(choix);
        haut.add(statTemperature);
        haut.add(statAir);
        haut.add(statSol);

        donnees.addColumn("Date");
        donnees.addColumn("Température (°C)");
        donnees.addColumn("Humidité air (%)");
        donnees.addColumn("Humidité sol (%)");
        tableau.setDefaultEditor(Object.class, null);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau), BorderLayout.CENTER);
    }

    // Ajoute dans la liste déroulante les serres qui n'y sont pas encore
    public void actualiserSerres(List<Serre> serres) {
        for (int i = choixSerre.getItemCount(); i < serres.size(); i++) {
            choixSerre.addItem(serres.get(i).getId());
        }
    }

    public void afficher(List<Mesure> mesures) {
        List<Double> temperatures = new ArrayList<Double>();
        List<Double> humiditesAir = new ArrayList<Double>();
        List<Double> humiditesSol = new ArrayList<Double>();

        donnees.setRowCount(0);
        for (int i = mesures.size() - 1; i >= 0; i--) {   // les plus récentes en haut
            Mesure mesure = mesures.get(i);
            donnees.addRow(new Object[] { mesure.getTimestamp(), mesure.getTemperature(),
                    mesure.getHumiditeAir(), mesure.getHumiditeSol() });
            temperatures.add(mesure.getTemperature());
            humiditesAir.add(mesure.getHumiditeAir());
            humiditesSol.add(mesure.getHumiditeSol());
        }

        if (mesures.size() > 0) {
            statTemperature.setText("  Température :  " + new Statistiques(temperatures));
            statAir.setText("  Humidité de l'air :  " + new Statistiques(humiditesAir));
            statSol.setText("  Humidité du sol :  " + new Statistiques(humiditesSol));
        }
    }

    // Renvoie null si aucune serre n'est encore connectée
    public String getSerreChoisie() {
        return (String) choixSerre.getSelectedItem();
    }

    public JTable getTableau() {
        return tableau;
    }

    public JButton getBoutonAfficher() {
        return boutonAfficher;
    }

    public JButton getBoutonExporter() {
        return boutonExporter;
    }
}
