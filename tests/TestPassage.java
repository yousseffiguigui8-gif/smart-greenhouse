import common.interfaces.GestionDonnees;
import common.model.*;
import common.enums.EtatSerre;
import server.network.Config;
import java.time.Instant;

public class TestPassage {
    // Pour ce test, on garde seulement la dernière mesure d’une serre.
    static class GestionTest implements GestionDonnees {
        Serre serre;
        Mesure derniere;

        public void enregistrerSerre(Serre s) { serre = s; }

        public void ajouterMesure(Mesure m) {
            if (serre == null || !serre.id().equals(m.serreId())) {
                throw new IllegalArgumentException("Serre inconnue");
            }
            derniere = m;
        }

        // Le test doit échouer si une autre opération est appelée.
        public void ajouterEvenement(Evenement e) { throw new UnsupportedOperationException(); }
        public void ajouterAlerte(Alerte a) { throw new UnsupportedOperationException(); }
        public void marquerInactive(String id) { throw new UnsupportedOperationException(); }
        public void marquerActive(String id) { throw new UnsupportedOperationException(); }
    }

    static void envoyerMesure(GestionDonnees gestion) {
        String date = Instant.now().toString();
        gestion.enregistrerSerre(new Serre("SERRE_01", "Tomates", "Agadir", 500,
                                           EtatSerre.ACTIVE, date));
        gestion.ajouterMesure(new Mesure("SERRE_01", 28.5, 65, 40, date));
    }

    public static void main(String[] args) throws Exception {
        Config config = new Config();
        System.out.println("UDP " + config.getPortUDP() + " | TCP " + config.getPortTCP());
        GestionTest gestion = new GestionTest();
        envoyerMesure(gestion);
        if (gestion.derniere == null || gestion.derniere.temperature() != 28.5) {
            throw new AssertionError("Mesure incorrecte");
        }
        System.out.println("Mesure reçue | " + gestion.derniere.serreId()
                           + " | " + gestion.derniere.temperature() + " C");
    }
}
