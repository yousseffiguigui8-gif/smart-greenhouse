import common.*;
import server.network.*;
import java.util.ArrayList;

public class TestAlertes {
    static class GestionTest extends TestActivite.GestionTest {
        ArrayList<Alerte> historique = new ArrayList<>();

        public void ajouterAlerte(Alerte a) {
            historique.add(a);
            super.ajouterAlerte(a);
        }
    }

    public static void main(String[] args) throws Exception {
        GestionTest gestion = new GestionTest();
        ArrayList<Alerte> historique = gestion.historique;
        Config config = new Config();
        GestionAlertes alertes = new GestionAlertes(config, gestion);

        double max = config.getTemperatureMax();
        for (double t : new double[]{max, max + 3, max + 5, max + 7, max}) {
            alertes.verifier(new Mesure("SERRE_01", t, config.getHumiditeAirMin(),
                    config.getHumiditeSolMin(), java.time.LocalDateTime.now().toString()));
        }

        if (historique.size() != 2 || historique.get(0).isResolue()
                || !historique.get(1).isResolue()
                || !historique.get(0).getId().equals(historique.get(1).getId())
                || alertes.nombreAlertesActives() != 0) {
            throw new AssertionError("Vérifier l'ouverture et la résolution");
        }
        System.out.println("Test alertes OK");
    }
}
