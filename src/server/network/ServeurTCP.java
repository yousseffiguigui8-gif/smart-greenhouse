package server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServeurTCP implements Runnable {
    private ServerSocket serveur;
    private GestionActivite activite;
    private GestionDonnees gestion;
    private Socket[] clients;

    public ServeurTCP(Config config, GestionActivite activite, GestionDonnees gestion)
            throws IOException {
        this.activite = activite;
        this.gestion = gestion;
        clients = new Socket[config.getThreadPoolSize()];
        serveur = new ServerSocket(config.getPortTCP());
    }

    public void run() {
        System.out.println("TCP sur le port " + serveur.getLocalPort());
        try {
            while (!serveur.isClosed()) {
                Socket client = serveur.accept();
                connecter(client);
            }
        } catch (IOException e) {
            if (!serveur.isClosed()) System.err.println(e.getMessage());
        } finally {
            close();
        }
    }

    private synchronized void connecter(Socket client) {
        if (serveur.isClosed()) {
            fermer(client);
            return;
        }
        // Chaque place correspond à une connexion. On peut réutiliser une place libérée.
        for (int i = 0; i < clients.length; i++) {
            if (clients[i] == null || clients[i].isClosed()) {
                clients[i] = client;
                ClientHandler traitement = new ClientHandler(client, activite, gestion);
                Thread thread = new Thread(traitement);
                thread.start();
                return;
            }
        }
        System.out.println("Serveur complet");
        fermer(client);
    }

    private void fermer(Socket client) {
        try {
            client.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public synchronized void close() {
        try {
            serveur.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        for (Socket client : clients) {
            if (client != null) fermer(client);
        }
    }
}
