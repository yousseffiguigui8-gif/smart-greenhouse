package server.network;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class Config {
    private int portUDP;
    private int portTCP;
    private int portRMI;
    private String rmiServiceName;
    private int bufferSize;
    private int threadPoolSize;
    private long timeout;
    private long checkInterval;
    private double temperatureMin;
    private double temperatureMax;
    private double humiditeAirMin;
    private double humiditeAirMax;
    private double humiditeSolMin;
    private double humiditeSolMax;

    public Config() throws IOException {
        this("config/server.properties");
    }

    public Config(String chemin) throws IOException {
        ArrayList<String> lignes = new ArrayList<>();
        BufferedReader fichier = new BufferedReader(new FileReader(chemin));
        try {
            String ligne;
            while ((ligne = fichier.readLine()) != null) {
                lignes.add(ligne);
            }
        } finally {
            fichier.close();
        }

        // Lire les réglages une seule fois au démarrage.
        portUDP = Integer.parseInt(lire(lignes, "udp.port"));
        portTCP = Integer.parseInt(lire(lignes, "tcp.port"));
        portRMI = Integer.parseInt(lire(lignes, "rmi.port"));
        rmiServiceName = lire(lignes, "rmi.service.name");
        bufferSize = Integer.parseInt(lire(lignes, "udp.buffer.size"));
        threadPoolSize = Integer.parseInt(lire(lignes, "thread.pool.size"));
        timeout = Long.parseLong(lire(lignes, "inactivity.timeout.ms"));
        checkInterval = Long.parseLong(lire(lignes, "inactivity.check.interval.ms"));
        temperatureMin = Double.parseDouble(lire(lignes, "threshold.temperature.min"));
        temperatureMax = Double.parseDouble(lire(lignes, "threshold.temperature.max"));
        humiditeAirMin = Double.parseDouble(lire(lignes, "threshold.humidite.air.min"));
        humiditeAirMax = Double.parseDouble(lire(lignes, "threshold.humidite.air.max"));
        humiditeSolMin = Double.parseDouble(lire(lignes, "threshold.humidite.sol.min"));
        humiditeSolMax = Double.parseDouble(lire(lignes, "threshold.humidite.sol.max"));
        verifier();
    }

    private String lire(ArrayList<String> lignes, String cle) {
        // Le fichier contient une ligne par réglage, sous la forme clé=valeur.
        for (String ligne : lignes) {
            String[] champs = ligne.split("=", 2);
            if (champs.length == 2 && champs[0].trim().equals(cle)) {
                if (champs[1].trim().isEmpty()) break;
                return champs[1].trim();
            }
        }
        throw new IllegalArgumentException("Paramètre manquant : " + cle);
    }

    private void verifier() {
        verifierPort(portUDP);
        verifierPort(portTCP);
        verifierPort(portRMI);
        if (portTCP == portRMI) {
            throw new IllegalArgumentException("TCP et RMI utilisent le même port");
        }

        if (bufferSize < 1 || bufferSize > 65535 || threadPoolSize < 1) {
            throw new IllegalArgumentException("Taille du buffer ou nombre de threads invalide");
        }
        if (timeout < 1 || checkInterval < 1) {
            throw new IllegalArgumentException("Les délais doivent être positifs");
        }

        verifierSeuils(temperatureMin, temperatureMax);
        verifierSeuils(humiditeAirMin, humiditeAirMax);
        verifierSeuils(humiditeSolMin, humiditeSolMax);
        if (humiditeAirMin < 0 || humiditeAirMax > 100
                || humiditeSolMin < 0 || humiditeSolMax > 100) {
            throw new IllegalArgumentException("L'humidité doit être comprise entre 0 et 100");
        }
    }

    private void verifierPort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port invalide : " + port);
        }
    }

    private void verifierSeuils(double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException("Seuils invalides : " + min + " et " + max);
        }
    }

    public int getPortUDP() { return portUDP; }
    public int getPortTCP() { return portTCP; }
    public int getPortRMI() { return portRMI; }
    public String getRmiServiceName() { return rmiServiceName; }
    public int getBufferSize() { return bufferSize; }
    public int getThreadPoolSize() { return threadPoolSize; }
    public long getTimeout() { return timeout; }
    public long getCheckInterval() { return checkInterval; }
    public double getTemperatureMin() { return temperatureMin; }
    public double getTemperatureMax() { return temperatureMax; }
    public double getHumiditeAirMin() { return humiditeAirMin; }
    public double getHumiditeAirMax() { return humiditeAirMax; }
    public double getHumiditeSolMin() { return humiditeSolMin; }
    public double getHumiditeSolMax() { return humiditeSolMax; }
}
