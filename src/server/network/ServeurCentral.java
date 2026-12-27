package server.network;

import java.io.IOException;

public class ServeurCentral {
    private final ReceptionUDP udp;
    private final ServeurTCP tcp;
    private final Thread surveillance;
    private boolean demarre;

    public ServeurCentral(Config config, GestionDonnees gestion) throws IOException {
        GestionActivite activite = new GestionActivite(config, gestion);
        GestionAlertes alertes = new GestionAlertes(config, gestion);
        udp = new ReceptionUDP(config, activite, alertes, gestion);
        try {
            tcp = new ServeurTCP(config, activite, gestion);
        } catch (IOException e) {
            udp.close();
            throw e;
        }
        surveillance = new Thread(activite);
    }

    public synchronized void demarrer() {
        if (demarre) throw new IllegalStateException("Serveur déjà démarré");
        demarre = true;
        new Thread(udp, "Reception-UDP").start();
        new Thread(tcp, "Reception-TCP").start();
        surveillance.start();
        System.out.println("Serveur central démarré");
    }

    public void close() {
        surveillance.interrupt();
        udp.close();
        tcp.close();
    }
}
