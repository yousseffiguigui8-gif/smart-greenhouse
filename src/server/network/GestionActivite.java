package server.network;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import common.interfaces.GestionDonnees;

public class GestionActivite {

    private final ConcurrentHashMap<String, Activite> activites;
    private final long timeout;
    private final GestionDonnees gestion;

    private static class Activite {
        long dernierMessage;
        LocalDateTime derniereConnexion;
        boolean active;

        Activite() {
            dernierMessage = System.nanoTime();
            derniereConnexion = LocalDateTime.now().withNano(0);
            active = true;
        }
    }

    public GestionActivite(Config config, GestionDonnees gestion) {
        this.activites = new ConcurrentHashMap<>();
        this.timeout = TimeUnit.MILLISECONDS.toNanos(config.getTimeout());
        this.gestion = gestion;
    }

    public void actualiser(String serreId) {

        Activite activite = activites.computeIfAbsent(
            serreId, id -> new Activite()
        );

        synchronized (activite) {

            activite.dernierMessage = System.nanoTime();
            activite.derniereConnexion = LocalDateTime.now().withNano(0);

            // La serre recommence à communiquer
            if (!activite.active) {

                activite.active = true;

                System.out.println("Serre reconnectée : " + serreId);

                gestion.marquerActive(serreId);
            }
        }
    }

    public void verifierInactivite() {

        for (String serreId : activites.keySet()) {

            Activite activite = activites.get(serreId);

            synchronized (activite) {

                long difference =
                    System.nanoTime() - activite.dernierMessage;

                if (activite.active && difference > timeout) {

                    activite.active = false;

                    System.out.println("Serre inactive : " + serreId);

                    gestion.marquerInactive(serreId);
                }
            }
        }
    }

    public boolean estActive(String serreId) {

        Activite activite = activites.get(serreId);

        if (activite == null) {
            return false;
        }

        synchronized (activite) {
            return activite.active;
        }
    }

    public LocalDateTime getDerniereConnexion(String serreId) {

        Activite activite = activites.get(serreId);

        if (activite == null) {
            return null;
        }

        synchronized (activite) {
            return activite.derniereConnexion;
        }
    }

    public int nombreSerres() {
        return activites.size();
    }
}