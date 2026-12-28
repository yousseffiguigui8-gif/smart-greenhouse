package server.network;

import common.Mesure;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class ReceptionUDP implements Runnable {
    private final DatagramSocket socket;
    private final int tailleBuffer;
    private final GestionActivite activite;
    private final GestionAlertes alertes;
    private final GestionDonnees gestion;

    public ReceptionUDP(Config config, GestionActivite activite,
                        GestionAlertes alertes, GestionDonnees gestion) throws IOException {
        this.activite = activite;
        this.alertes = alertes;
        this.gestion = gestion;
        tailleBuffer = config.getBufferSize();
        socket = new DatagramSocket(config.getPortUDP());
    }

    @Override
    public void run() {
        // Un octet de plus permet de repérer les paquets trop longs.
        byte[] buffer = new byte[tailleBuffer + 1];
        System.out.println("UDP sur le port " + socket.getLocalPort());

        while (!socket.isClosed()) {
            DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
            try {
                socket.receive(paquet);
                if (paquet.getLength() > tailleBuffer) {
                    System.err.println("Paquet UDP trop long");
                    continue;
                }

                String message = new String(buffer, 0,
                        paquet.getLength(), StandardCharsets.UTF_8);

                Mesure mesure = convertirMesure(message);
                activite.actualiser(mesure.getSerreId());
                gestion.ajouterMesure(mesure);
                alertes.verifier(mesure);
            } catch (IOException e) {
                if (!socket.isClosed()) System.err.println("Erreur UDP : " + e.getMessage());
                break;
            } catch (RuntimeException e) {
                System.err.println("Traitement UDP impossible : " + e.getMessage());
            }
        }
        close();
    }

    private Mesure convertirMesure(String message) {
        // MESURE ; id ; température ; humidité air ; humidité sol ; date
        String[] champs = message.split(";", -1);
        if (champs.length != 6 || !champs[0].equals("MESURE") || champs[1].isBlank()) {
            throw new IllegalArgumentException("Format de mesure incorrect");
        }

        double temperature = Double.parseDouble(champs[2]);
        double air = Double.parseDouble(champs[3]);
        double sol = Double.parseDouble(champs[4]);

        if (!Double.isFinite(temperature) || !humiditeValide(air) || !humiditeValide(sol)) {
            throw new IllegalArgumentException("Valeurs invalides");
        }
        LocalDateTime.parse(champs[5]);
        return new Mesure(champs[1].trim(), temperature, air, sol, champs[5]);
    }

    private boolean humiditeValide(double valeur) {
        return valeur >= 0 && valeur <= 100;
    }

    public void close() {
        socket.close();
    }
}
