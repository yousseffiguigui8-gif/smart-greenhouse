package agent;

import java.time.LocalDateTime;

public class TestTCP {

    public static void main(String[] args) {
        FileEvents file = new FileEvents();
        Thread envoi = new Thread(new EnvoiTCP("SERRE_01", "Serre de l'inpt", "Rabat", 500,
                file, "localhost", 5001));
        envoi.start();
        try {
            Thread.sleep(2000);
            file.ajouter("EVENEMENT;SERRE_01;DEPASSEMENT_SEUIL;Temperature 36.2 > 35;"
                    + LocalDateTime.now().withNano(0));
            Thread.sleep(2000);
            file.ajouter("EVENEMENT;SERRE_01;PANNE_CAPTEUR;Capteur humiditeSol en panne;"
                    + LocalDateTime.now().withNano(0));
            Thread.sleep(2000);
            file.ajouter("EVENEMENT;SERRE_01;RETOUR_NORMAL;Temperature 30.1 revenue a la normale;"
                    + LocalDateTime.now().withNano(0));
            Thread.sleep(1000);
        } catch (InterruptedException e) {

        }
        System.exit(0);
    }
}
