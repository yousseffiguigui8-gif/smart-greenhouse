import common.model.*;
import server.network.*;
import java.util.ArrayList;
import java.util.List;

public class TestAlertes {
    public static void main(String[] args) throws Exception {
        List<Alerte> historique = new ArrayList<>();
        TestActivite.GestionTest gestion = new TestActivite.GestionTest() {
            @Override
            public void ajouterAlerte(Alerte a) {
                historique.add(a);
                super.ajouterAlerte(a);
            }
        };
        Config config = new Config();
        GestionAlertes alertes = new GestionAlertes(config, gestion);
        Seuils s = config.getSeuils();
        double max = s.temperatureMax();
        for (double t : new double[]{max, max + 3, max + 5, max + 7, max}) {
            alertes.verifier(new Mesure("SERRE_01", t, s.humiditeAirMin(),
                    s.humiditeSolMin(), java.time.LocalDateTime.now().toString()));
        }

        if (historique.size() != 2 || historique.get(0).resolue()
                || !historique.get(1).resolue()
                || !historique.get(0).id().equals(historique.get(1).id())
                || alertes.nombreAlertesActives() != 0) {
            throw new AssertionError("Vérifier l'ouverture et la résolution");
        }
        System.out.println("Test alertes OK");
    }
}
