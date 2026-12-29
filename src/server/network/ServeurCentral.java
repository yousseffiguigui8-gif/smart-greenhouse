package server.network;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import server.rmi.Serre_RMI_Impl;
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
        Thread mesures = new Thread(udp);
        Thread connexions = new Thread(tcp);
        mesures.start();
        connexions.start();
        surveillance.start();
        System.out.println("Serveur central démarré");
    }

    public void close() {
        surveillance.interrupt();
        udp.close();
        tcp.close();
    }
    public static void main(String[] args) {
    try {
        Config config = new Config();

        Serre_RMI_Impl service = new Serre_RMI_Impl();

        ServeurCentral serveur = new ServeurCentral(config, service);

        int portRMI = config.getPortRMI();
        String nomService = config.getRmiServiceName();

        Registry registry = LocateRegistry.createRegistry(portRMI);

        registry.rebind(nomService, service);

        serveur.demarrer();

        System.out.println("Service RMI enregistré");

    } catch (Exception e) {
        System.err.println("Erreur serveur : " + e.getMessage());
        System.exit(1);
    }
}
}
