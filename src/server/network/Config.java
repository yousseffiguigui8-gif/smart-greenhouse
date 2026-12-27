package server.network;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class Config {
    private ArrayList<String> lignes = new ArrayList<>();

    public Config() throws IOException {
        this("config/server.properties");
    }

    public Config(String chemin) throws IOException {
        BufferedReader fichier = new BufferedReader(new FileReader(chemin));
        try {
            String ligne = fichier.readLine();
            while (ligne != null) {
                lignes.add(ligne);
                ligne = fichier.readLine();
            }
        } finally {
            fichier.close();
        }
        verifier();
    }

    private void verifier() {
        verifierPort(getPortUDP());
        verifierPort(getPortTCP());
        verifierPort(getPortRMI());
        if (getPortTCP() == getPortRMI()) {
            throw new IllegalArgumentException("TCP et RMI utilisent le même port");
        }
        getRmiServiceName();

        if (getBufferSize() < 1 || getBufferSize() > 65535 || getThreadPoolSize() < 1) {
            throw new IllegalArgumentException("Taille du buffer ou nombre de threads invalide");
        }
        if (getTimeout() < 1 || getCheckInterval() < 1) {
            throw new IllegalArgumentException("Les délais doivent être positifs");
        }

        verifierSeuils(getTemperatureMin(), getTemperatureMax());
        verifierSeuils(getHumiditeAirMin(), getHumiditeAirMax());
        verifierSeuils(getHumiditeSolMin(), getHumiditeSolMax());
        if (getHumiditeAirMin() < 0 || getHumiditeAirMax() > 100
                || getHumiditeSolMin() < 0 || getHumiditeSolMax() > 100) {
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

    private String lire(String cle) {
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

    public int getPortUDP() {
        return Integer.parseInt(lire("udp.port"));
    }

    public int getPortTCP() {
        return Integer.parseInt(lire("tcp.port"));
    }

    public int getPortRMI() {
        return Integer.parseInt(lire("rmi.port"));
    }

    public String getRmiServiceName() {
        return lire("rmi.service.name");
    }

    public int getBufferSize() {
        return Integer.parseInt(lire("udp.buffer.size"));
    }

    public int getThreadPoolSize() {
        return Integer.parseInt(lire("thread.pool.size"));
    }

    public long getTimeout() {
        return Long.parseLong(lire("inactivity.timeout.ms"));
    }

    public long getCheckInterval() {
        return Long.parseLong(lire("inactivity.check.interval.ms"));
    }

    public double getTemperatureMin() {
        return Double.parseDouble(lire("threshold.temperature.min"));
    }

    public double getTemperatureMax() {
        return Double.parseDouble(lire("threshold.temperature.max"));
    }

    public double getHumiditeAirMin() {
        return Double.parseDouble(lire("threshold.humidite.air.min"));
    }

    public double getHumiditeAirMax() {
        return Double.parseDouble(lire("threshold.humidite.air.max"));
    }

    public double getHumiditeSolMin() {
        return Double.parseDouble(lire("threshold.humidite.sol.min"));
    }

    public double getHumiditeSolMax() {
        return Double.parseDouble(lire("threshold.humidite.sol.max"));
    }
}
