package server.network;

import common.Serre;
import common.Evenement;
import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;

public class ClientHandler implements Runnable {
    private Socket client;
    private GestionActivite activite;
    private GestionDonnees gestion;
    private String serreId;

    public ClientHandler(Socket client, GestionActivite activite, GestionDonnees gestion) {
        this.client = client;
        this.activite = activite;
        this.gestion = gestion;
    }

    public void run() {
        try {
            InputStreamReader lecteur = new InputStreamReader(client.getInputStream(), "UTF-8");
            BufferedReader entree = new BufferedReader(lecteur);
            String ligne;
            while ((ligne = entree.readLine()) != null) {
                try {
                    traiter(ligne);
                } catch (RuntimeException e) {
                    System.err.println("Erreur de traitement TCP : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Connexion interrompue : " + e.getMessage());
        } finally {
            try {
                client.close();
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private void traiter(String ligne) {
        // IDENTIFICATION ; id ; nom ; site ; surface
        // EVENEMENT ; id ; type ; description ; date
        String[] champs = ligne.split(";", -1);
        if (champs.length != 5 || champs[1].isBlank() || champs[2].isBlank()
                || champs[3].isBlank()) {
            throw new IllegalArgumentException("Format TCP incorrect");
        }
        String id = champs[1].trim();
        if (champs[0].equals("IDENTIFICATION")) {
            identifier(id, champs[2], champs[3], Double.parseDouble(champs[4]));
        } else if (champs[0].equals("EVENEMENT")) {
            evenement(id, champs[2].trim(), champs[3].trim(), champs[4].trim());
        } else {
            throw new IllegalArgumentException("Message inconnu");
        }
    }

    private void identifier(String id, String nom, String site, double surface) {
        if (serreId != null || surface <= 0 || !Double.isFinite(surface)) {
            throw new IllegalArgumentException("Identification incorrecte");
        }
        String date = LocalDateTime.now().withNano(0).toString();
        Serre serre = new Serre(id, nom, site, surface, "ACTIVE", date);
        gestion.enregistrerSerre(serre);
        serreId = id;
        activite.actualiser(id);
    }

    private void evenement(String id, String type, String description, String date) {
        if (!id.equals(serreId)) {
            throw new IllegalArgumentException("Serre non identifiée sur cette connexion");
        }
        boolean connu = type.equals("DEPASSEMENT_SEUIL") || type.equals("PANNE_CAPTEUR")
                || type.equals("RETOUR_NORMAL") || type.equals("EVENEMENT_CONFIGURE");
        if (!connu) throw new IllegalArgumentException("Type inconnu");
        LocalDateTime.parse(date);
        activite.actualiser(id);
        gestion.ajouterEvenement(new Evenement(id, type, description, date));
    }
}
