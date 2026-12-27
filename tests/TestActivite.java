import server.network.Config;
import server.network.GestionActivite;
import server.network.SurveillanceInactivite;

import common.interfaces.GestionDonnees;
import common.model.*;

public class TestActivite {

    static class GestionTest implements GestionDonnees {

        public void enregistrerSerre(Serre serre) {}

        public void ajouterMesure(Mesure mesure) {}

        public void ajouterEvenement(Evenement evenement) {}

        public void ajouterAlerte(Alerte alerte) {}

        public void marquerInactive(String serreId) {
            System.out.println("[TEST] Passage à INACTIVE : " + serreId);
        }

        public void marquerActive(String serreId) {
            System.out.println("[TEST] Passage à ACTIVE : " + serreId);
        }
    }

    public static void main(String[] args) throws Exception {

        Config config = new Config();

        GestionTest gestion = new GestionTest();

        GestionActivite activite =
            new GestionActivite(config, gestion);

        SurveillanceInactivite surveillance =
            new SurveillanceInactivite(config, activite);

        surveillance.demarrer();

        try {

            activite.actualiser("SERRE_01");
            activite.actualiser("SERRE_02");

            System.out.println("Nombre de serres : "
                + activite.nombreSerres());

            // Seule la première serre continue à communiquer
            for (int i = 0; i < 6; i++) {

                activite.actualiser("SERRE_01");

                System.out.println("Message reçu de SERRE_01");

                Thread.sleep(5000);
            }

            System.out.println("SERRE_01 active : "
                + activite.estActive("SERRE_01"));

            System.out.println("SERRE_02 active : "
                + activite.estActive("SERRE_02"));

            // Reconnexion de la deuxième serre
            activite.actualiser("SERRE_02");

            System.out.println("SERRE_02 active : "
                + activite.estActive("SERRE_02"));

        } finally {
            surveillance.arreter();
        }
    }
}