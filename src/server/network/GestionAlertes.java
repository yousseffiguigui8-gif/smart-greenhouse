package server.network;

import common.interfaces.GestionDonnees;
import common.model.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GestionAlertes {
    private final GestionDonnees gestion;
    private final Seuils seuils;
    private final Map<String, Alerte> alertes = new HashMap<>();
    private final Map<String, LocalDateTime> dernieresDates = new HashMap<>();

    public GestionAlertes(Config config, GestionDonnees gestion) {
        this.gestion = gestion;
        seuils = config.getSeuils();
    }

    public synchronized void verifier(Mesure m) {
        LocalDateTime date = LocalDateTime.parse(m.timestamp());
        LocalDateTime precedente = dernieresDates.get(m.serreId());

        // Un paquet en retard ne doit pas fermer une alerte plus récente.
        if (precedente != null && date.isBefore(precedente)) return;

        verifierParametre(m, "Temperature", m.temperature(),
                seuils.temperatureMin(), seuils.temperatureMax());
        verifierParametre(m, "HumiditeAir", m.humiditeAir(),
                seuils.humiditeAirMin(), seuils.humiditeAirMax());
        verifierParametre(m, "HumiditeSol", m.humiditeSol(),
                seuils.humiditeSolMin(), seuils.humiditeSolMax());
        dernieresDates.put(m.serreId(), date);
    }

    private void verifierParametre(Mesure m, String nom, double valeur, double min, double max) {
        String cle = m.serreId() + "/" + nom;
        Alerte ancienne = alertes.get(cle);
        boolean horsSeuil = valeur < min || valeur > max;

        if (horsSeuil && ancienne == null) {
            String message = nom + " hors seuil : " + valeur + " (min=" + min + ", max=" + max + ")";
            Alerte alerte = new Alerte(UUID.randomUUID().toString(), m.serreId(),
                    message, m.timestamp(), false);
            gestion.ajouterAlerte(alerte);
            alertes.put(cle, alerte);
        } else if (!horsSeuil && ancienne != null) {
            // Conserver la date d'ouverture et l'identifiant de l'alerte.
            Alerte resolue = new Alerte(ancienne.id(), ancienne.serreId(),
                    ancienne.message(), ancienne.timestamp(), true);
            gestion.ajouterAlerte(resolue);
            alertes.remove(cle);
        }
    }

    public synchronized int nombreAlertesActives() {
        return alertes.size();
    }
}
