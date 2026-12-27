package server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServeurTCP implements Runnable {

    private final int port;
    private final int nombreThreads;

    public ServeurTCP(Config config) {
        this.port = config.getPortTCP();
        this.nombreThreads = config.getThreadPoolSize();
    }

    @Override
    public void run() {

        ExecutorService pool =
            Executors.newFixedThreadPool(nombreThreads);

        try (ServerSocket serveur = new ServerSocket(port)) {

            System.out.println("Serveur TCP démarré sur le port " + port);

            while (true) {

                Socket client = serveur.accept();

                System.out.println("Connexion de "
                    + client.getRemoteSocketAddress());

                pool.execute(new ClientHandler(client));
            }

        } catch (IOException e) {
            System.err.println("Erreur TCP : " + e.getMessage());

        } finally {
            pool.shutdown();
        }
    }
}