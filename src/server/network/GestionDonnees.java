package server.network;

import common.Alerte;
import common.Evenement;
import common.Mesure;
import common.Serre;

public interface GestionDonnees {
    // Une reconnexion conserve l’historique de la serre.
    void enregistrerSerre(Serre serre);

    // Une mesure reçue en retard appartient quand même à l’historique.
    void ajouterMesure(Mesure mesure);

    void ajouterEvenement(Evenement evenement);

    // On garde le même identifiant quand une alerte est résolue.
    void ajouterAlerte(Alerte alerte);

    void marquerInactive(String serreId);
    void marquerActive(String serreId);
}
