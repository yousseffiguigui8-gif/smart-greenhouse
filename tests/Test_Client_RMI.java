package client;

import common.Alerte;
import common.Evenement;
import common.Mesure;
import common.Serre;
import common.SerreRMI;
import java.rmi.Naming;
import java.util.List;

public class Test_Client_RMI {

    public static void main(String[] args) {
        try {
            String url = "rmi://localhost:1099/SerreService";
            SerreRMI service = (SerreRMI) Naming.lookup(url);

            List<Serre> serres = service.getSerres();
            System.out.println("=== Serres (" + serres.size() + ") ===");
            for (int i = 0; i < serres.size(); i++) {
                System.out.println(serres.get(i));
            }

            List<Alerte> alertes = service.getAlertes();
            System.out.println("=== Alertes (" + alertes.size() + ") ===");
            for (int i = 0; i < alertes.size(); i++) {
                System.out.println(alertes.get(i));
            }

            List<Evenement> evenements = service.getEvenements();
            System.out.println("=== Evenements (" + evenements.size() + ") ===");
            for (int i = 0; i < evenements.size(); i++) {
                System.out.println(evenements.get(i));
            }

            if (serres.size() > 0) {
                String id = serres.get(0).getId();
                List<Mesure> mesures = service.getMesures(id);
                System.out.println("=== Mesures de " + id + " (" + mesures.size() + ") ===");
                for (int i = 0; i < mesures.size(); i++) {
                    System.out.println(mesures.get(i));
                }
            }
        } catch (Exception e) {
            System.out.println("Erreur client RMI : " + e.getMessage());
        }
    }
}
