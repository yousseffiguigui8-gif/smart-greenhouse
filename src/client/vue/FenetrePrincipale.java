package client.vue;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

// Fenêtre principale : quatre onglets, et en bas les notifications.
public class FenetrePrincipale extends JFrame {

    private TableauBordVue tableauBordVue = new TableauBordVue();
    private AlertesVue alertesVue = new AlertesVue();
    private HistoriqueVue historiqueVue = new HistoriqueVue();
    private InterventionVue interventionVue;
    private JTextArea notifications = new JTextArea(5, 40);
    private JLabel etatConnexion = new JLabel(" Connecté au serveur");

    public FenetrePrincipale(String role) {
        setTitle("Surveillance des serres - " + role);
        interventionVue = new InterventionVue(role);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Tableau de bord", tableauBordVue);
        onglets.addTab("Alertes", alertesVue);
        onglets.addTab("Historique", historiqueVue);
        onglets.addTab("Interventions", interventionVue);

        notifications.setEditable(false);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(new JLabel(" Notifications"), BorderLayout.NORTH);
        bas.add(new JScrollPane(notifications), BorderLayout.CENTER);
        bas.add(etatConnexion, BorderLayout.SOUTH);

        add(onglets, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public void ajouterNotification(String texte) {
        notifications.append(" " + texte + "\n");
    }

    public void afficherEtatConnexion(String texte) {
        etatConnexion.setText(" " + texte);
    }

    public void afficherMessage(String texte) {
        JOptionPane.showMessageDialog(this, texte);
    }

    public TableauBordVue getTableauBordVue() {
        return tableauBordVue;
    }

    public AlertesVue getAlertesVue() {
        return alertesVue;
    }

    public HistoriqueVue getHistoriqueVue() {
        return historiqueVue;
    }

    public InterventionVue getInterventionVue() {
        return interventionVue;
    }
}
