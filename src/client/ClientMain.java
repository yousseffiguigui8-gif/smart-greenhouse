package client;

import java.io.FileReader;
import java.util.Properties;

import client.controleur.ConnexionControleur;
import client.vue.ConnexionVue;

// Démarre l'interface : lit la configuration puis ouvre la fenêtre de connexion.
public class ClientMain {

    public static void main(String[] args) throws Exception {
        Properties config = new Properties();
        config.load(new FileReader("config/client.properties"));

        ConnexionVue vue = new ConnexionVue();
        new ConnexionControleur(vue, config);
        vue.setVisible(true);
    }
}
