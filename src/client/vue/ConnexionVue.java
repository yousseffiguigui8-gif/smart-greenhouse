package client.vue;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// Fenêtre de connexion : identifiant et mot de passe.
public class ConnexionVue extends JFrame {

    private JTextField champLogin = new JTextField();
    private JPasswordField champMotDePasse = new JPasswordField();
    private JButton boutonConnexion = new JButton("Se connecter");
    private JLabel message = new JLabel("");

    public ConnexionVue() {
        setTitle("Connexion");
        setLayout(new GridLayout(3, 2, 10, 10));   // 3 lignes, 2 colonnes

        add(new JLabel("  Identifiant"));
        add(champLogin);
        add(new JLabel("  Mot de passe"));
        add(champMotDePasse);
        add(message);
        add(boutonConnexion);

        setSize(420, 160);
        setLocationRelativeTo(null);   // centre la fenêtre
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public String getLogin() {
        return champLogin.getText();
    }

    public String getMotDePasse() {
        return new String(champMotDePasse.getPassword());
    }

    public JButton getBoutonConnexion() {
        return boutonConnexion;
    }

    public void afficherMessage(String texte) {
        message.setText("  " + texte);
    }
}
