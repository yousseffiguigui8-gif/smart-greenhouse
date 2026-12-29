package server;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

import server.network.Config;
import server.network.ServeurCentral;
import server.rmi.Serre_RMI_Impl;

public class Serre_RMI_Serveur {

    public static void main(String[] args) {
        try {
            Config config = new Config();
            Serre_RMI_Impl service = new Serre_RMI_Impl();

            // Demarrage du serveur reseau (UDP, TCP et surveillance)
            ServeurCentral serveur = new ServeurCentral(config, service);
            serveur.demarrer();

            // Lancement du registre RMI et enregistrement de l'objet distant
            int portRMI = config.getPortRMI();
            String nomService = config.getRmiServiceName();
            LocateRegistry.createRegistry(portRMI);

            String url = "rmi://localhost:" + portRMI + "/" + nomService;
            Naming.rebind(url, service);

            System.out.println("Enregistrement RMI effectue : " + url);
        } catch (Exception e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
    }
}
