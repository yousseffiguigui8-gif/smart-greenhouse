package server.network;

import common.interfaces.GestionDonnees;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class GestionActivite {
    private final ConcurrentHashMap<String, Activite> activites = new ConcurrentHashMap<>();
    private final GestionDonnees gestion;
    private final long timeout;

    private static class Activite {
        long dernierMessage = System.nanoTime();
        LocalDateTime date = LocalDateTime.now();
        boolean active = true;
    }

    public GestionActivite(Config config, GestionDonnees gestion) {
        this.gestion = gestion;
        timeout = TimeUnit.MILLISECONDS.toNanos(config.getTimeout());
    }

    public void actualiser(String id) {
        Activite a = activites.computeIfAbsent(id, cle -> new Activite());
        // Les deux protocoles partagent le même verrou pour une serre donnée.
        synchronized (a) {
            a.dernierMessage = System.nanoTime();
            a.date = LocalDateTime.now().withNano(0);
            if (!a.active) {
                gestion.marquerActive(id);
                a.active = true;
            }
        }
    }

    public void verifierInactivite() {
        activites.forEach((id, a) -> {
            synchronized (a) {
                if (a.active && System.nanoTime() - a.dernierMessage > timeout) {
                    gestion.marquerInactive(id);
                    a.active = false;
                }
            }
        });
    }

    public boolean estActive(String id) {
        Activite a = activites.get(id);
        if (a == null) return false;
        synchronized (a) {
            return a.active;
        }
    }

    public LocalDateTime getDerniereConnexion(String id) {
        Activite a = activites.get(id);
        if (a == null) return null;
        synchronized (a) {
            return a.date;
        }
    }

    public int nombreSerres() {
        return activites.size();
    }
}
