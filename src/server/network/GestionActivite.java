package server.network;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class GestionActivite implements Runnable {
    private class Activite {
        String id;
        long dernierMessage;
        LocalDateTime date;
        boolean active = true;
    }

    private ArrayList<Activite> serres = new ArrayList<>();
    private GestionDonnees gestion;
    private long delai;
    private long intervalle;

    public GestionActivite(Config config, GestionDonnees gestion) {
        this.gestion = gestion;
        delai = config.getTimeout();
        intervalle = config.getCheckInterval();
    }

    private Activite chercher(String id) {
        for (Activite serre : serres) {
            if (serre.id.equals(id)) return serre;
        }
        return null;
    }

    // Les threads TCP et UDP utilisent la même liste.
    public synchronized void actualiser(String id) {
        Activite serre = chercher(id);
        if (serre == null) {
            serre = new Activite();
            serre.id = id;
            serres.add(serre);
        }
        serre.dernierMessage = System.currentTimeMillis();
        serre.date = LocalDateTime.now().withNano(0);
        if (!serre.active) {
            gestion.marquerActive(id);
            serre.active = true;
        }
    }

    public synchronized void verifierInactivite() {
        long maintenant = System.currentTimeMillis();
        for (Activite serre : serres) {
            long silence = maintenant - serre.dernierMessage;
            if (serre.active && silence >= delai) {
                gestion.marquerInactive(serre.id);
                serre.active = false;
            }
        }
    }

    public void run() {
        // sleep libère le processeur sans bloquer les mises à jour TCP et UDP.
        while (true) {
            try {
                Thread.sleep(intervalle);
                verifierInactivite();
            } catch (InterruptedException e) {
                return;
            } catch (RuntimeException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    public synchronized boolean estActive(String id) {
        Activite serre = chercher(id);
        return serre != null && serre.active;
    }

    public synchronized LocalDateTime getDerniereConnexion(String id) {
        Activite serre = chercher(id);
        if (serre == null) return null;
        return serre.date;
    }

    public synchronized int nombreSerres() {
        return serres.size();
    }
}
