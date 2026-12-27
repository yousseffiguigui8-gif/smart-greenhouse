package agent;

import java.io.FileReader;
import java.util.Properties;

public class AgentSerre {

    public static void main(String[] args) throws Exception {

        String fichier = "config/serre1.properties";
        if (args.length > 0) {
            fichier = args[0];
        }

        Properties config = new Properties();
        config.load(new FileReader(fichier));

        String id = config.getProperty("serre.id");
        String nom = config.getProperty("serre.nom");
        String site = config.getProperty("serre.site");
        double surface = Double.parseDouble(config.getProperty("serre.surface"));

        String adresse = config.getProperty("serveur.adresse");
        int portUDP = Integer.parseInt(config.getProperty("udp.port"));
        int portTCP = Integer.parseInt(config.getProperty("tcp.port"));
        int periode = Integer.parseInt(config.getProperty("envoi.periode.ms"));

        String typeScenario = config.getProperty("scenario.type");
        int debut = Integer.parseInt(config.getProperty("scenario.debut"));
        int duree = Integer.parseInt(config.getProperty("scenario.duree"));

        Capteur temperature = new Capteur("temperature",
                Double.parseDouble(config.getProperty("temperature.initiale")),
                Double.parseDouble(config.getProperty("temperature.variation")),
                Double.parseDouble(config.getProperty("temperature.min")),
                Double.parseDouble(config.getProperty("temperature.max")));

        Capteur humiditeAir = new Capteur("humiditeAir",
                Double.parseDouble(config.getProperty("humiditeAir.initiale")),
                Double.parseDouble(config.getProperty("humiditeAir.variation")),
                Double.parseDouble(config.getProperty("humiditeAir.min")),
                Double.parseDouble(config.getProperty("humiditeAir.max")));

        Capteur humiditeSol = new Capteur("humiditeSol",
                Double.parseDouble(config.getProperty("humiditeSol.initiale")),
                Double.parseDouble(config.getProperty("humiditeSol.variation")),
                Double.parseDouble(config.getProperty("humiditeSol.min")),
                Double.parseDouble(config.getProperty("humiditeSol.max")));

        FileEvents file = new FileEvents();
        Scenario scenario = new Scenario(typeScenario, debut, duree, temperature, humiditeAir, humiditeSol);

        SimulateurCapteurs simulateur = new SimulateurCapteurs(temperature, humiditeAir, humiditeSol, id, file);
        EnvoiUDP envoiUDP = new EnvoiUDP(id, temperature, humiditeAir, humiditeSol, adresse, portUDP, periode);
        EnvoiTCP envoiTCP = new EnvoiTCP(id, nom, site, surface, file, adresse, portTCP);
        envoiUDP.setScenario(scenario);
        envoiTCP.setScenario(scenario);

        System.out.println("\n Agent " + id + " (" + nom + ", " + site + ") - scénario : " + typeScenario + " \n ");
        new Thread(simulateur).start();
        new Thread(envoiUDP).start();
        new Thread(envoiTCP).start();
        new Thread(scenario).start();
    }
}
