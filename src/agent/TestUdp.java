package agent;

public class TestUdp {

    public static void main(String[] args) {
        Capteur temperature = new Capteur("temperature", 24.0, 0.5);
        Capteur humiditeAir = new Capteur("humiditeAir", 60.0, 1.0);
        Capteur humiditeSol = new Capteur("humiditeSol", 40.0, 1.0);

        Thread simulateur = new Thread(new SimulateurCapteurs(temperature, humiditeAir, humiditeSol));
        Thread envoi = new Thread(new EnvoiUDP("SERRE_01", temperature, humiditeAir, humiditeSol, "localhost", 5000, 2000));
        simulateur.start();
        envoi.start();
    }
}
