package agent;

public class TestScenario {

    public static void main(String[] args) {
        String type = "CANICULE";
        if (args.length > 0) {
            type = args[0];
        }

        Capteur temperature = new Capteur("temperature", 30.0, 0.3, 15, 35);
        Capteur humiditeAir = new Capteur("humiditeAir", 60.0, 0.5, 30, 80);
        Capteur humiditeSol = new Capteur("humiditeSol", 30.0, 0.5, 20, 70);
        FileEvents file = new FileEvents();

        Scenario scenario = new Scenario(type, 3, 12, temperature, humiditeAir, humiditeSol);

        EnvoiUDP envoiUDP = new EnvoiUDP("SERRE_01", temperature, humiditeAir, humiditeSol, "localhost", 5000, 2000);
        EnvoiTCP envoiTCP = new EnvoiTCP("SERRE_01", "Serre de l'inpt", "Rabat", 500, file, "localhost", 5001);
        envoiUDP.setScenario(scenario);
        envoiTCP.setScenario(scenario);

        new Thread(new SimulateurCapteurs(temperature, humiditeAir, humiditeSol, "SERRE_01", file)).start();
        new Thread(envoiUDP).start();
        new Thread(envoiTCP).start();
        new Thread(scenario).start();

        try {
            Thread.sleep(32000);
        } catch (InterruptedException e) {
        }
        System.exit(0);
    }
}
