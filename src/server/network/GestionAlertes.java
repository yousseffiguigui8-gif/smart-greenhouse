package server.network;

import common.Alerte;
import common.Mesure;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class GestionAlertes {
    private Config config;
    private GestionDonnees gestion;
    private ArrayList<Mesure> dernieres = new ArrayList<>();
    private ArrayList<Alerte> ouvertes = new ArrayList<>();
    private int compteur = 0;
    private String session = "A-" + System.currentTimeMillis() + "-";

    public GestionAlertes(Config config, GestionDonnees gestion) {
        this.config = config;
        this.gestion = gestion;
    }

    public synchronized void verifier(Mesure m) {
        // Une ancienne mesure UDP ne doit pas annuler une alerte récente.
        LocalDateTime date = LocalDateTime.parse(m.getTimestamp());
        for (int i = 0; i < dernieres.size(); i++) {
            Mesure ancienne = dernieres.get(i);
            if (ancienne.getSerreId().equals(m.getSerreId())) {
                if (date.isBefore(LocalDateTime.parse(ancienne.getTimestamp()))) return;
                dernieres.remove(i);
                break;
            }
        }
        dernieres.add(m);

        verifierCapteur(m, "Temperature", m.getTemperature(),
                config.getTemperatureMin(), config.getTemperatureMax());
        verifierCapteur(m, "HumiditeAir", m.getHumiditeAir(),
                config.getHumiditeAirMin(), config.getHumiditeAirMax());
        verifierCapteur(m, "HumiditeSol", m.getHumiditeSol(),
                config.getHumiditeSolMin(), config.getHumiditeSolMax());
    }

    private void verifierCapteur(Mesure m, String capteur, double valeur, double min, double max) {
        String id = m.getSerreId();
        boolean horsSeuil = valeur < min || valeur > max;
        for (int i = 0; i < ouvertes.size(); i++) {
            Alerte a = ouvertes.get(i);
            if (a.getSerreId().equals(id) && a.getCapteur().equals(capteur)) {
                if (!horsSeuil) {
                    gestion.ajouterAlerte(new Alerte(a.getId(), id, capteur,
                            a.getMessage(), a.getTimestamp(), true));
                    ouvertes.remove(i);
                }
                return;
            }
        }

        if (horsSeuil) {
            compteur++;
            String message = capteur + " hors seuil : " + valeur + " (min=" + min + ", max=" + max + ")";
            Alerte alerte = new Alerte(session + compteur, id, capteur, message, m.getTimestamp(), false);
            gestion.ajouterAlerte(alerte);
            ouvertes.add(alerte);
        }
    }

    public synchronized int nombreAlertesActives() {
        return ouvertes.size();
    }
}
