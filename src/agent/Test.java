package agent;

public class Test {

    public static void main(String[] args) {
        Capteur temperature = new Capteur("temperature", 24.0, 0.5);
        Capteur humiditeAir = new Capteur("humiditeAir", 60.0, 1.0);
        Capteur humiditeSol = new Capteur("humiditeSol", 40.0, 1.0);

        Thread simulateur = new Thread(new SimulateurCapteurs(temperature, humiditeAir, humiditeSol));
        simulateur.start();

        for (int i = 0; i < 10; i++) {
            System.out.println("Temperature : " + temperature.getValeur());
            System.out.println("Humidite de l'air : " + humiditeAir.getValeur());
            System.out.println("Humidite du sol : " + humiditeSol.getValeur());
            if (i == 7) {
                System.out.println("\nPanne du capteur de l'humidite du sol\n");
                humiditeSol.setEtat(false);
            }
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {

            }

        }
        System.exit(0);
    }
}
