package client.vue;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import common.Alerte;
import common.Evenement;

// Onglet 2 : les alertes du serveur (en haut) et les événements des agents (en bas).
public class AlertesVue extends JPanel {

    private DefaultTableModel donneesAlertes = new DefaultTableModel();
    private DefaultTableModel donneesEvenements = new DefaultTableModel();
    private JTable tableauAlertes = new JTable(donneesAlertes);
    private JTable tableauEvenements = new JTable(donneesEvenements);
    private JButton boutonExporter = new JButton("Exporter les alertes en CSV");

    public AlertesVue() {
        setLayout(new BorderLayout());

        donneesAlertes.addColumn("Serre");
        donneesAlertes.addColumn("Capteur");
        donneesAlertes.addColumn("Message");
        donneesAlertes.addColumn("Date");
        donneesAlertes.addColumn("État");

        donneesEvenements.addColumn("Serre");
        donneesEvenements.addColumn("Type d'événement");
        donneesEvenements.addColumn("Description");
        donneesEvenements.addColumn("Date");

        tableauAlertes.setDefaultEditor(Object.class, null);
        tableauEvenements.setDefaultEditor(Object.class, null);
        tableauAlertes.getColumn("État").setCellRenderer(new CouleurEtat());

        JPanel centre = new JPanel(new GridLayout(2, 1, 0, 10));   // un tableau au-dessus de l'autre
        centre.add(new JScrollPane(tableauAlertes));
        centre.add(new JScrollPane(tableauEvenements));

        add(centre, BorderLayout.CENTER);
        add(boutonExporter, BorderLayout.SOUTH);
    }

    // On parcourt les listes à l'envers pour avoir les plus récentes en haut
    public void afficher(List<Alerte> alertes, List<Evenement> evenements) {
        donneesAlertes.setRowCount(0);
        for (int i = alertes.size() - 1; i >= 0; i--) {
            Alerte alerte = alertes.get(i);
            String etat = "OUVERTE";
            if (alerte.isResolue()) {
                etat = "RESOLUE";
            }
            donneesAlertes.addRow(new Object[] { alerte.getSerreId(), alerte.getCapteur(),
                    alerte.getMessage(), alerte.getTimestamp(), etat });
        }

        donneesEvenements.setRowCount(0);
        for (int i = evenements.size() - 1; i >= 0; i--) {
            Evenement evenement = evenements.get(i);
            donneesEvenements.addRow(new Object[] { evenement.getSerreId(), evenement.getType(),
                    evenement.getDescription(), evenement.getTimestamp() });
        }
    }

    public JTable getTableauAlertes() {
        return tableauAlertes;
    }

    public JButton getBoutonExporter() {
        return boutonExporter;
    }
}
