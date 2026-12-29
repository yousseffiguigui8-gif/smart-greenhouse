package client.controleur;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import client.modele.ClientRMI;
import common.Alerte;
import common.Evenement;
import common.Intervention;
import common.Mesure;
import common.Serre;

// Thread qui redemande les données au serveur toutes les 3 secondes.
public class Actualisation implements Runnable {

    private ClientRMI client;
    private PrincipalControleur controleur;
    private int periode;   // en millisecondes

    public Actualisation(ClientRMI client, PrincipalControleur controleur, int periode) {
        this.client = client;
        this.controleur = controleur;
        this.periode = periode;
    }

    public void run() {
        boolean connecte = true;

        while (true) {
            try {
                if (connecte == false) {
                    client.connecter();   // le serveur a peut-être redémarré
                }

                List<Serre> serres = client.getSerres();
                List<Mesure> dernieresMesures = new ArrayList<Mesure>();
                for (Serre serre : serres) {
                    dernieresMesures.add(client.getDerniereMesure(serre.getId()));
                }
                List<Alerte> alertes = client.getAlertes();
                List<Evenement> evenements = client.getEvenements();
                List<Intervention> interventions = client.getInterventions();
                connecte = true;

                // Seul le thread de Swing a le droit de modifier l'affichage
                SwingUtilities.invokeLater(() -> controleur.afficher(
                        serres, dernieresMesures, alertes, evenements, interventions));

            } catch (Exception e) {
                connecte = false;
                SwingUtilities.invokeLater(() -> controleur.signalerPanne());
            }

            try {
                Thread.sleep(periode);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
