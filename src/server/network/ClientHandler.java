package server.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import common.model.Serre;
import common.model.Evenement;
import common.enums.EtatSerre;
import common.enums.TypeEvenement;

public class ClientHandler implements Runnable {

    private final Socket client;
    private String serreId;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {

        try (
            Socket socket = client;

            BufferedReader entree = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            )
        ) {

            System.out.println("Traitement par "
                + Thread.currentThread().getName());

            String message;

            while ((message = entree.readLine()) != null) {

                try {
                    traiterMessage(message);

                } catch (IllegalArgumentException e) {
                    System.err.println("Message invalide : "
                        + e.getMessage());
                }
            }

        } catch (SocketException e) {

            System.err.println("Connexion interrompue : "
                + e.getMessage());

        } catch (IOException e) {

            System.err.println("Erreur client : " + e.getMessage());
        }

        System.out.println("Client déconnecté : "
            + client.getRemoteSocketAddress());
    }

    private void traiterMessage(String message) {

        String[] donnees = message.split(";", -1);

        if (donnees.length != 5) {
            throw new IllegalArgumentException("Format incorrect");
        }

        switch (donnees[0]) {

            case "IDENTIFICATION":

                if (serreId != null) {
                    throw new IllegalArgumentException("Agent déjà identifié");
                }

                Serre serre = convertirSerre(donnees);
                serreId = serre.id();

                System.out.println("Serre enregistrée : " + serre.id());
                System.out.println("Nom : " + serre.nom());
                System.out.println("Site : " + serre.site());
                System.out.println("Surface : " + serre.surface());

                break;

            case "EVENEMENT":

                if (serreId == null || !serreId.equals(donnees[1])) {
                    throw new IllegalArgumentException("Identification incorrecte");
                }

                Evenement evenement = convertirEvenement(donnees);

                System.out.println("Serre : " + evenement.serreId());
                System.out.println("Type : " + evenement.type());
                System.out.println("Description : " + evenement.description());
                System.out.println("Date : " + evenement.timestamp());

                break;

            default:

                throw new IllegalArgumentException("Type de message inconnu");
        }
    }

    private Serre convertirSerre(String[] donnees) {

        String id = donnees[1];
        String nom = donnees[2];
        String site = donnees[3];
        double surface = Double.parseDouble(donnees[4]);

        if (id.isBlank() || nom.isBlank() || site.isBlank()
                || !Double.isFinite(surface) || surface <= 0) {
            throw new IllegalArgumentException("Informations serre invalides");
        }

        return new Serre(
            id,
            nom,
            site,
            surface,
            EtatSerre.ACTIVE,
            LocalDateTime.now().withNano(0).toString()
        );
    }

    private Evenement convertirEvenement(String[] donnees) {

        String id = donnees[1];
        TypeEvenement type = TypeEvenement.valueOf(donnees[2]);
        String description = donnees[3];
        String timestamp = donnees[4];

        return new Evenement(id, type, description, timestamp);
    }
}