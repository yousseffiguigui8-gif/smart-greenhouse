package server.network;

import common.interfaces.GestionDonnees;
import common.model.Mesure;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class ReceptionUDP implements Runnable, AutoCloseable {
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

                String message = new String(paquet.getData(), paquet.getOffset(),
                        paquet.getLength(), StandardCharsets.UTF_8);

                Mesure mesure = convertirMesure(message);
                activite.actualiser(mesure.serreId());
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
        String[] d = message.split(";", -1);
        if (d.length != 6 || !d[0].equals("MESURE") || d[1].isBlank()) {
            throw new IllegalArgumentException("Format de mesure incorrect");
        }

        double temperature = Double.parseDouble(d[2]);
        double air = Double.parseDouble(d[3]);
        double sol = Double.parseDouble(d[4]);

        if (!Double.isFinite(temperature) || !Double.isFinite(air) || !Double.isFinite(sol)
                || air < 0 || air > 100 || sol < 0 || sol > 100) {
            throw new IllegalArgumentException("Valeurs invalides");
        }
        LocalDateTime.parse(d[5]);
        return new Mesure(d[1].trim(), temperature, air, sol, d[5]);
    }

    @Override
    public void close() {
        socket.close();
    }
}
