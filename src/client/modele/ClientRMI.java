package client.modele;

import java.rmi.Naming;
import java.util.List;

import common.Alerte;
import common.Evenement;
import common.Intervention;
import common.Mesure;
import common.Serre;
import common.SerreRMI;

// La seule classe de l'interface qui parle au serveur.
public class ClientRMI {

    private String adresse;
    private SerreRMI service;   // l'objet distant (le stub)

    public ClientRMI(String adresse) {
        this.adresse = adresse;
    }

    // Cherche l'objet distant dans le registre RMI
    public synchronized void connecter() throws Exception {
        service = (SerreRMI) Naming.lookup(adresse);
    }

    // Renvoie "ADMIN", "TECHNICIEN" ou null si le compte est faux
    public synchronized String seConnecter(String login, String motDePasse) throws Exception {
        return service.seConnecter(login, motDePasse);
    }

    // ----- Lecture des données -----

    public synchronized List<Serre> getSerres() throws Exception {
        return service.getSerres();
    }

    public synchronized List<Mesure> getMesures(String serreId) throws Exception {
        return service.getMesures(serreId);
    }

    // Renvoie null si la serre n'a encore envoyé aucune mesure
    public synchronized Mesure getDerniereMesure(String serreId) throws Exception {
        List<Mesure> mesures = service.getMesures(serreId);
        if (mesures.size() == 0) {
            return null;
        }
        return mesures.get(mesures.size() - 1);
    }

    public synchronized List<Alerte> getAlertes() throws Exception {
        return service.getAlertes();
    }

    public synchronized List<Evenement> getEvenements() throws Exception {
        return service.getEvenements();
    }

    public synchronized List<Intervention> getInterventions() throws Exception {
        return service.getInterventions();
    }

    // ----- Actions sur les interventions -----

    public synchronized void creerIntervention(String serreId, String description) throws Exception {
        service.creerIntervention(serreId, description);
    }

    // Les trois méthodes suivantes renvoient false si le serveur refuse

    public synchronized boolean affecter(int id, String equipe) throws Exception {
        return service.affecter(id, equipe);
    }

    public synchronized boolean prendreEnCharge(int id) throws Exception {
        return service.prendreEnCharge(id);
    }

    public synchronized boolean cloturer(int id) throws Exception {
        return service.cloturer(id);
    }
}
