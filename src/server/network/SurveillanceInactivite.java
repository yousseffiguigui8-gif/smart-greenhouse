package server.network;

import java.util.concurrent.*;

public class SurveillanceInactivite {
    private final GestionActivite activite;
    private final long intervalle;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public SurveillanceInactivite(Config config, GestionActivite activite) {
        this.activite = activite;
        intervalle = config.getCheckInterval();
    }

    public void demarrer() {
        scheduler.scheduleAtFixedRate(this::verifier, intervalle, intervalle, TimeUnit.MILLISECONDS);
    }

    private void verifier() {
        try {
            activite.verifierInactivite();
        } catch (RuntimeException e) {
            System.err.println("Erreur de surveillance : " + e.getMessage());
        }
    }

    public void arreter() {
        scheduler.shutdown();
    }
}
