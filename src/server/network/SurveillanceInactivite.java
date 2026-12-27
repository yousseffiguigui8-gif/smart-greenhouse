package server.network;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SurveillanceInactivite {

    private final GestionActivite activite;
    private final long intervalle;
    private final ScheduledExecutorService scheduler;

    public SurveillanceInactivite(Config config, GestionActivite activite) {

        this.activite = activite;
        this.intervalle = config.getCheckInterval();

        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void demarrer() {

        scheduler.scheduleAtFixedRate(
            this::verifier,
            intervalle,
            intervalle,
            TimeUnit.MILLISECONDS
        );

        System.out.println("Surveillance des agents démarrée");
    }

    private void verifier() {

        try {
            activite.verifierInactivite();

        } catch (RuntimeException e) {
            System.err.println("Erreur de surveillance : "
                + e.getMessage());
        }
    }

    public void arreter() {
        scheduler.shutdown();
    }
}