import common.interfaces.GestionDonnees;
import common.model.*;
import server.network.*;

public class TestActivite {
    static class GestionTest implements GestionDonnees {
        public void enregistrerSerre(Serre s) { System.out.println("[SERRE] " + s); }
        public void ajouterMesure(Mesure m) { System.out.println("[MESURE] " + m); }
        public void ajouterEvenement(Evenement e) { System.out.println("[EVENEMENT] " + e); }
        public void ajouterAlerte(Alerte a) {
            String etat = a.resolue() ? "[RETOUR NORMAL] " : "[ALERTE] ";
            System.out.println(etat + a.serreId() + " " + a.id() + " " + a.message());
        }
        public void marquerInactive(String id) { System.out.println("[INACTIVE] " + id); }
        public void marquerActive(String id) { System.out.println("[ACTIVE] " + id); }
    }

    public static void main(String[] args) throws Exception {
        Config config = new Config();
        GestionActivite activite = new GestionActivite(config, new GestionTest());
        activite.actualiser("SERRE_01");
        activite.actualiser("SERRE_02");
        Thread.sleep(config.getTimeout() + 100);
        activite.actualiser("SERRE_01");
        activite.verifierInactivite();
        if (!activite.estActive("SERRE_01") || activite.estActive("SERRE_02")) {
            throw new AssertionError("Erreur de détection");
        }
        activite.actualiser("SERRE_02");
        if (!activite.estActive("SERRE_02")) throw new AssertionError("Reconnexion manquée");
        System.out.println("Test activité OK");
    }
}
