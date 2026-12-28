package server.rmi;

import common.Alerte;
import common.Evenement;
import common.Mesure;
import common.Serre;
import common.SerreRMI;
import server.network.GestionDonnees;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class SerreRMIImpl extends UnicastRemoteObject implements SerreRMI, GestionDonnees {

    private List<Serre> serres = new ArrayList<Serre>();
    private List<Mesure> mesures = new ArrayList<Mesure>();
    private List<Evenement> evenements = new ArrayList<Evenement>();
    private List<Alerte> alertes = new ArrayList<Alerte>();

    public SerreRMIImpl() throws RemoteException {
        super();
    }

    // --- Methodes appelees par UDP / TCP ---

    public synchronized void enregistrerSerre(Serre serre) {
        for (int i = 0; i < serres.size(); i++) {
            if (serres.get(i).getId().equals(serre.getId())) {
                serres.set(i, serre);
                return;
            }
        }
        serres.add(serre);
    }

    public synchronized void ajouterMesure(Mesure mesure) {
        mesures.add(mesure);
    }

    public synchronized void ajouterEvenement(Evenement evenement) {
        evenements.add(evenement);
    }

    public synchronized void ajouterAlerte(Alerte alerte) {
        for (int i = 0; i < alertes.size(); i++) {
            if (alertes.get(i).getId().equals(alerte.getId())) {
                alertes.set(i, alerte);
                return;
            }
        }
        alertes.add(alerte);
    }

    public synchronized void marquerInactive(String serreId) {
        changerEtat(serreId, "INACTIVE");
    }

    public synchronized void marquerActive(String serreId) {
        changerEtat(serreId, "ACTIVE");
    }

    private void changerEtat(String serreId, String nouvelEtat) {
        for (int i = 0; i < serres.size(); i++) {
            Serre s = serres.get(i);
            if (s.getId().equals(serreId)) {
                Serre copie = new Serre(s.getId(), s.getNom(), s.getSite(),
                        s.getSurface(), nouvelEtat, s.getDerniereConnexion());
                serres.set(i, copie);
                return;
            }
        }
    }

    // --- Methodes appelees par RMI ---

    public synchronized List<Serre> getSerres() throws RemoteException {
        return new ArrayList<Serre>(serres);
    }

    public synchronized List<Mesure> getMesures(String serreId) throws RemoteException {
        List<Mesure> res = new ArrayList<Mesure>();
        for (int i = 0; i < mesures.size(); i++) {
            Mesure m = mesures.get(i);
            if (m.getSerreId().equals(serreId)) {
                res.add(m);
            }
        }
        return res;
    }

    public synchronized List<Alerte> getAlertes() throws RemoteException {
        return new ArrayList<Alerte>(alertes);
    }

    public synchronized List<Evenement> getEvenements() throws RemoteException {
        return new ArrayList<Evenement>(evenements);
    }
}
