package server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class ServeurTCP implements Runnable {
    private ServerSocket serveur;
    private GestionActivite activite;
    private GestionDonnees gestion;
    private ArrayList<Socket> clients = new ArrayList<>();
    private int maximum;

    public ServeurTCP(Config config, GestionActivite activite, GestionDonnees gestion)
            throws IOException {
        this.activite = activite;
        this.gestion = gestion;
        maximum = config.getThreadPoolSize();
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
        // Retirer les connexions terminées avant de compter les clients.
        for (int i = clients.size() - 1; i >= 0; i--) {
            if (clients.get(i).isClosed()) clients.remove(i);
        }
        if (serveur.isClosed() || clients.size() >= maximum) {
            fermer(client);
            return;
        }
        clients.add(client);
        ClientHandler traitement = new ClientHandler(client, activite, gestion);
        Thread thread = new Thread(traitement);
        thread.start();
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
        for (Socket client : clients) fermer(client);
        clients.clear();
    }
}
