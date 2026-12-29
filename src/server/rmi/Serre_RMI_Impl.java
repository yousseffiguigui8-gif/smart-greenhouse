package server.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.io.*;

import common.Alerte;
import common.Evenement;
import common.Intervention;
import common.Mesure;
import common.Serre;
import common.SerreRMI;
import server.network.GestionDonnees;

public class Serre_RMI_Impl extends UnicastRemoteObject implements SerreRMI, GestionDonnees {

    private List<Serre> serres = new ArrayList<Serre>();
    private List<Mesure> mesures = new ArrayList<Mesure>();
    private List<Evenement> evenements = new ArrayList<Evenement>();
    private List<Alerte> alertes = new ArrayList<Alerte>();
    private List<Intervention> interventions = new ArrayList<>();


    public Serre_RMI_Impl() throws RemoteException {
        super();
        charger();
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
        boolean trouvee = false;
        for (int i = 0; i < alertes.size(); i++) {
            if (alertes.get(i).getId().equals(alerte.getId())) {
                alertes.set(i, alerte);
                trouvee = true;
                break;
            }
        }
        if (!trouvee){alertes.add(alerte);}
        if (alerte.isResolue()) {
            changerEtat(alerte.getSerreId(), "ACTIVE");
            return ;
        } else {
            changerEtat(alerte.getSerreId(), "EN_ALERTE");
            return ;
        }
    }

    public synchronized Intervention creerIntervention1(String serreId, String description)throws RemoteException {
    Intervention i = new Intervention(interventions.size() + 1, serreId, description);
    interventions.add(i);
    return i;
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
// Connection
    public String seConnecter(String login, String motDePasse) throws RemoteException {
        if (login.equals("admin") && motDePasse.equals("adminJAVA")) return "ADMIN";
        if (login.equals("tech") && motDePasse.equals("techJAVA")) return "TECHNICIEN";
        System.out.println("login or password false");
        return null; // 
    }
    
    @Override
    public synchronized Intervention creerIntervention(String serreId, String description) throws RemoteException {
        Intervention i = new Intervention(interventions.size() + 1, serreId, description);
        interventions.add(i);
        sauvegarder();
        return i;
    }

    @Override
    public synchronized boolean affecter(int id, String equipe) throws RemoteException {
        for (Intervention i : interventions) {
            if (equipe.equals(i.getEquipe()) && !i.getEtat().equals("CLOTUREE")) {
                return false; // équipe déjà occupée
            }
        }
        Intervention i = chercher(id, "CREEE");
        if (i == null) return false;
        i.setEquipe(equipe);
        i.setEtat("AFFECTEE");
        sauvegarder();
        return true;
    }

    @Override
    public synchronized boolean prendreEnCharge(int id) throws RemoteException {
        boolean ok = changer(id, "AFFECTEE", "EN_COURS");
        if (ok){sauvegarder();}
        return ok;
    }

    @Override
    public synchronized boolean cloturer(int id) throws RemoteException {
        boolean ok = changer(id, "EN_COURS", "CLOTUREE");
        if (ok){sauvegarder();}
        return ok;
    }

    @Override
    public synchronized List<Intervention> getInterventions() throws RemoteException {
        return new ArrayList<>(interventions);
    }

    private Intervention chercher(int id, String etat) {
        for (Intervention i : interventions) {
            if (i.getId() == id && i.getEtat().equals(etat)) return i;
        }
        return null;
    }

    private boolean changer(int id, String avant, String apres) {
        Intervention i = chercher(id, avant);
        if (i == null) return false;
        i.setEtat(apres);
        return true;
    }
        // ===== Sauvegarde dans un fichier =====
    private void sauvegarder() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("interventions.dat"))) {
            out.writeObject(interventions);
        } catch (IOException e) {
            System.out.println("Erreur de sauvegarde : " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void charger() {
        if (!new File("interventions.dat").exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("interventions.dat"))) {
            interventions = (List<Intervention>) in.readObject();
        } catch (Exception e) {
            System.out.println("Erreur de lecture : " + e.getMessage());
        }
    }
}
