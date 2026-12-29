package client.controleur;

import java.util.Properties;

import client.modele.ClientRMI;
import client.vue.ConnexionVue;
import client.vue.FenetrePrincipale;

// Réagit au bouton "Se connecter".
public class ConnexionControleur {

    private ConnexionVue vue;
    private Properties config;

    public ConnexionControleur(ConnexionVue vue, Properties config) {
        this.vue = vue;
        this.config = config;
        vue.getBoutonConnexion().addActionListener(e -> connecter());
    }

    private void connecter() {
        String adresse = "rmi://" + config.getProperty("serveur.adresse") + ":"
                + config.getProperty("rmi.port") + "/" + config.getProperty("rmi.service.name");
        try {
            ClientRMI client = new ClientRMI(adresse);
            client.connecter();
            String role = client.seConnecter(vue.getLogin(), vue.getMotDePasse());

            if (role == null) {
                vue.afficherMessage("Compte incorrect");
            } else {
                ouvrirFenetrePrincipale(client, role);
            }
        } catch (Exception e) {
            vue.afficherMessage("Serveur injoignable");
        }
    }

    private void ouvrirFenetrePrincipale(ClientRMI client, String role) {
        FenetrePrincipale fenetre = new FenetrePrincipale(role);
        PrincipalControleur controleur = new PrincipalControleur(fenetre, client);
        String[] equipes = config.getProperty("equipes").split(",");
        new InterventionControleur(fenetre, client, equipes);

        fenetre.setVisible(true);
        vue.dispose();   // ferme la fenêtre de connexion

        int periode = Integer.parseInt(config.getProperty("actualisation.ms"));
        Actualisation actualisation = new Actualisation(client, controleur, periode);
        new Thread(actualisation).start();
    }
}
