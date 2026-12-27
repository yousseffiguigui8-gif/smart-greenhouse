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
        Alerte ouverte = chercher(id, capteur);
        boolean horsSeuil = valeur < min || valeur > max;

        if (horsSeuil && ouverte == null) {
            compteur++;
            String message = capteur + " hors seuil : " + valeur + " (min=" + min + ", max=" + max + ")";
            Alerte alerte = new Alerte(session + compteur, id, capteur, message, m.getTimestamp(), false);
            gestion.ajouterAlerte(alerte);
            ouvertes.add(alerte);
        } else if (!horsSeuil && ouverte != null) {
            // Le retour à la normale conserve le numéro de l'alerte.
            Alerte resolue = new Alerte(ouverte.getId(), id, capteur,
                    ouverte.getMessage(), ouverte.getTimestamp(), true);
            gestion.ajouterAlerte(resolue);
            ouvertes.remove(ouverte);
        }
    }

    private Alerte chercher(String id, String capteur) {
        for (Alerte a : ouvertes) {
            if (a.getSerreId().equals(id) && a.getCapteur().equals(capteur)) return a;
        }
        return null;
    }

    public synchronized int nombreAlertesActives() {
        return ouvertes.size();
    }
}
