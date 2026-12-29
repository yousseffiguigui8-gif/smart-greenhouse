package client.vue;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import common.Intervention;

// Onglet 4 : la liste des interventions et les boutons pour les gérer.
public class InterventionVue extends JPanel {

    private DefaultTableModel donnees = new DefaultTableModel();
    private JTable tableau = new JTable(donnees);
    private JButton boutonCreer = new JButton("Créer");
    private JButton boutonAffecter = new JButton("Affecter une équipe");
    private JButton boutonPrendreEnCharge = new JButton("Prendre en charge");
    private JButton boutonCloturer = new JButton("Clôturer");

    public InterventionVue(String role) {
        setLayout(new BorderLayout());

        donnees.addColumn("Numéro");
        donnees.addColumn("Serre");
        donnees.addColumn("Description");
        donnees.addColumn("Équipe");
        donnees.addColumn("État");
        tableau.setDefaultEditor(Object.class, null);
        tableau.getColumn("État").setCellRenderer(new CouleurEtat());

        JPanel boutons = new JPanel();
        if (role.equals("ADMIN")) {   // le technicien ne voit pas ces deux boutons
            boutons.add(boutonCreer);
            boutons.add(boutonAffecter);
        }
        boutons.add(boutonPrendreEnCharge);
        boutons.add(boutonCloturer);

        add(new JScrollPane(tableau), BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
    }

    public void afficher(List<Intervention> interventions) {
        int ligneChoisie = tableau.getSelectedRow();   // -1 si aucune ligne n'est choisie

        donnees.setRowCount(0);
        for (Intervention intervention : interventions) {
            String equipe = intervention.getEquipe();
            if (equipe == null) {
                equipe = "-";
            }
            donnees.addRow(new Object[] { intervention.getId(), intervention.getSerreId(),
                    intervention.getDescription(), equipe, intervention.getEtat() });
        }

        // Vider le tableau efface la sélection : on la remet
        if (ligneChoisie >= 0 && ligneChoisie < donnees.getRowCount()) {
            tableau.setRowSelectionInterval(ligneChoisie, ligneChoisie);
        }
    }

    // Numéro de l'intervention choisie, ou -1 si aucune ligne n'est sélectionnée
    public int getNumeroChoisi() {
        int ligne = tableau.getSelectedRow();
        if (ligne == -1) {
            return -1;
        }
        return (int) donnees.getValueAt(ligne, 0);
    }

    public JButton getBoutonCreer() {
        return boutonCreer;
    }

    public JButton getBoutonAffecter() {
        return boutonAffecter;
    }

    public JButton getBoutonPrendreEnCharge() {
        return boutonPrendreEnCharge;
    }

    public JButton getBoutonCloturer() {
        return boutonCloturer;
    }
}
