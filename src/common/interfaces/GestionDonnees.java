package common.interfaces;

import common.model.Alerte;
import common.model.Evenement;
import common.model.Mesure;
import common.model.Serre;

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
