package server.network;

import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import common.model.Mesure;

public class ReceptionUDP implements Runnable {

    private final int port;
    private final int tailleBuffer;

    public ReceptionUDP(Config config) {
        this.port = config.getPortUDP();
        this.tailleBuffer = config.getBufferSize();
    }

    @Override
    public void run() {

        try (DatagramSocket socket = new DatagramSocket(port)) {

            System.out.println("Serveur UDP démarré sur le port " + port);

            byte[] buffer = new byte[tailleBuffer];

            while (true) {

                DatagramPacket paquet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(paquet);

                String message = new String(
                    paquet.getData(),
                    paquet.getOffset(),
                    paquet.getLength(),
                    StandardCharsets.UTF_8
                );

                try {
                    Mesure mesure = convertirMesure(message);

                    System.out.println("Serre : " + mesure.serreId());
                    System.out.println("Température : " + mesure.temperature());
                    System.out.println("Humidité air : " + mesure.humiditeAir());
                    System.out.println("Humidité sol : " + mesure.humiditeSol());
                    System.out.println("Date : " + mesure.timestamp());
                    System.out.println();

                } catch (IllegalArgumentException e) {
                    System.err.println("Mesure invalide : " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Erreur UDP : " + e.getMessage());
        }
    }

    private Mesure convertirMesure(String message) {

        String[] donnees = message.split(";", -1);

        if (donnees.length != 6 || !donnees[0].equals("MESURE")) {
            throw new IllegalArgumentException("Format incorrect");
        }

        String serreId = donnees[1];

        double temperature = Double.parseDouble(donnees[2]);
        double humiditeAir = Double.parseDouble(donnees[3]);
        double humiditeSol = Double.parseDouble(donnees[4]);

        String timestamp = donnees[5];

        return new Mesure(
            serreId,
            temperature,
            humiditeAir,
            humiditeSol,
            timestamp
        );
    }
}