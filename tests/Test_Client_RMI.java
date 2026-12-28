
import java.rmi.Naming;
import java.util.List;

import common.Alerte;
import common.Evenement;
import common.Intervention;
import common.Mesure;
import common.Serre;
import common.SerreRMI;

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

            // --- Test des interventions ---
            System.out.println("=== Test interventions ===");
            Intervention a = service.creerIntervention("SERRE_01", "Verifier la ventilation");
            Intervention b = service.creerIntervention("SERRE_01", "Verifier l'arrosage");

            System.out.println("Affecter 1re : " + service.affecter(a.getId(), "Equipe A"));    // true
            System.out.println("Affecter 2e : " + service.affecter(b.getId(), "Equipe A"));     // false : occupee
            System.out.println("Prendre en charge : " + service.prendreEnCharge(a.getId()));   // true
            System.out.println("Cloturer : " + service.cloturer(a.getId()));                   // true
            System.out.println("Reaffecter 2e : " + service.affecter(b.getId(), "Equipe A"));   // true : libre

            List<Intervention> interventions = service.getInterventions();
            for (int i = 0; i < interventions.size(); i++) {
                System.out.println(interventions.get(i));
            }
        } catch (Exception e) {
            System.out.println("Erreur client RMI : " + e.getMessage());
        }
    }
}