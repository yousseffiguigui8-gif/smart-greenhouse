package server.network;

import common.enums.*;
import common.model.*;
import common.interfaces.GestionDonnees;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class ClientHandler implements Runnable {
    private final Socket client;
    private final GestionActivite activite;
    private final GestionDonnees gestion;
    private String serreId;

    public ClientHandler(Socket client, GestionActivite activite, GestionDonnees gestion) {
        this.client = client;
        this.activite = activite;
        this.gestion = gestion;
    }

    @Override
    public void run() {
        try (Socket socket = client;
             BufferedReader entree = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = entree.readLine()) != null) {
                try {
                    traiterMessage(ligne);
                } catch (RuntimeException e) {
                    System.err.println("Traitement TCP impossible : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Connexion interrompue : " + e.getMessage());
        }
        // Les mesures UDP peuvent continuer après la fermeture de cette connexion.
        System.out.println("Client déconnecté : " + client.getRemoteSocketAddress());
    }

    private void traiterMessage(String message) {
        String[] d = message.split(";", -1);
        if (d.length != 5 || d[1].isBlank() || d[2].isBlank() || d[3].isBlank()) {
            throw new IllegalArgumentException("Format TCP incorrect");
        }
        String id = d[1].trim();

        switch (d[0]) {
            case "IDENTIFICATION":
                if (serreId != null) throw new IllegalArgumentException("Déjà identifié");
                double surface = Double.parseDouble(d[4]);
                if (!Double.isFinite(surface) || surface <= 0) {
                    throw new IllegalArgumentException("Surface incorrecte");
                }
                Serre serre = new Serre(id, d[2], d[3], surface, EtatSerre.ACTIVE,
                        LocalDateTime.now().withNano(0).toString());
                gestion.enregistrerSerre(serre);
                serreId = id;
                activite.actualiser(id);
                break;

            case "EVENEMENT":
                if (!id.equals(serreId)) throw new IllegalArgumentException("Identification incorrecte");
                TypeEvenement type = TypeEvenement.valueOf(d[2]);
                LocalDateTime.parse(d[4]);
                Evenement evenement = new Evenement(id, type, d[3], d[4]);
                activite.actualiser(id);
                gestion.ajouterEvenement(evenement);
                break;

            default:
                throw new IllegalArgumentException("Message inconnu");
        }
    }
}
