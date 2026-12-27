package server.network;

import common.interfaces.GestionDonnees;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.*;

public class ServeurTCP implements Runnable, AutoCloseable {
    private final ServerSocket serveur;
    private final GestionActivite activite;
    private final GestionDonnees gestion;
    private final ExecutorService pool;
    private final Set<Socket> clients = ConcurrentHashMap.newKeySet();

    public ServeurTCP(Config config, GestionActivite activite, GestionDonnees gestion)
            throws IOException {
        this.activite = activite;
        this.gestion = gestion;
        int n = config.getThreadPoolSize();
        // Chaque connexion reste ouverte. On refuse le surplus au lieu de le laisser en attente.
        pool = new ThreadPoolExecutor(n, n, 0, TimeUnit.SECONDS, new SynchronousQueue<>());
        serveur = new ServerSocket(config.getPortTCP());
    }

    @Override
    public void run() {
        System.out.println("TCP sur le port " + serveur.getLocalPort());
        try {
            while (!serveur.isClosed()) {
                Socket client = serveur.accept();
                clients.add(client);
                try {
                    pool.execute(() -> {
                        try {
                            new ClientHandler(client, activite, gestion).run();
                        } finally {
                            clients.remove(client);
                        }
                    });
                } catch (RejectedExecutionException e) {
                    clients.remove(client);
                    fermer(client);
                    System.err.println("Aucun thread TCP disponible");
                }
            }
        } catch (IOException e) {
            if (!serveur.isClosed()) System.err.println("Erreur TCP : " + e.getMessage());
        } finally {
            close();
        }
    }

    private void fermer(Socket socket) {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void close() {
        pool.shutdown();
        try {
            serveur.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        clients.forEach(this::fermer);
    }
}
