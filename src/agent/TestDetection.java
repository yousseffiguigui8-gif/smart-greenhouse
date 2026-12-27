package agent;

// Test: le simulateur détecte seul les événements, EnvoiTCP les envoie
public class TestDetection {

    public static void main(String[] args) {
        // Température qui démarre près du seuil (35) et qui bouge beaucoup -> alertes rapides
        Capteur temperature = new Capteur("temperature", 34.0, 1.5, 15, 35);
        Capteur humiditeAir = new Capteur("humiditeAir", 60.0, 1.0, 30, 80);
        Capteur humiditeSol = new Capteur("humiditeSol", 40.0, 1.0, 20, 70);

        FileEvents file = new FileEvents();

        Thread simulateur = new Thread(new SimulateurCapteurs(temperature, humiditeAir, humiditeSol,
                "Serre_01", file));
        Thread envoiTCP = new Thread(new EnvoiTCP("Serre_01", "Serre de l'inpt", "Rabat", 500,
                file, "localhost", 5001));

        simulateur.start();
        envoiTCP.start();

        try {
            Thread.sleep(10000);
            System.out.println("\n Panne du capteur humiditeSol \n");
            humiditeSol.setEtat(false);
            Thread.sleep(8000);
            System.out.println("\n Réparation du capteur humiditeSol \n");
            humiditeSol.setEtat(true);
            Thread.sleep(8000);
        } catch (InterruptedException e) {
        }
        System.exit(0);
    }
}
