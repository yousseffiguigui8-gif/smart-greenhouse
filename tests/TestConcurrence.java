import java.rmi.Naming;
import common.Intervention;
import common.SerreRMI;

public class TestConcurrence {
    public static void main(String[] args) throws Exception {
        SerreRMI service = (SerreRMI) Naming.lookup("rmi://localhost:1099/SerreService");
        String equipe = "Equipe Test " + System.currentTimeMillis();

        // 20 threads demandent la même équipe pour 20 interventions différentes.
        boolean[] resultats = new boolean[20];
        Thread[] threads = new Thread[20];
        for (int k = 0; k < 20; k++) {
            int numero = k;
            Intervention i = service.creerIntervention("SERRE_01", "Test " + k);
            threads[k] = new Thread(() -> {
                try {
                    resultats[numero] = service.affecter(i.getId(), equipe);
                } catch (Exception e) {
                    System.out.println("Erreur : " + e.getMessage());
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        int reussites = 0;
        for (boolean r : resultats) if (r) reussites++;
        System.out.println("Affectations réussies : " + reussites + " (attendu : 1)");
    }
}
