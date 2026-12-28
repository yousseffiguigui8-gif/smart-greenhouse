package common;
import common.Utilisateur;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface SerreRMI extends Remote {

    List<Serre> getSerres() throws RemoteException;

    List<Mesure> getMesures(String serreId) throws RemoteException;

    List<Alerte> getAlertes() throws RemoteException;

    List<Evenement> getEvenements() throws RemoteException;

    Intervention creerIntervention(String serreId, String description) throws RemoteException;

    boolean affecter(int id, String equipe) throws RemoteException;

    boolean prendreEnCharge(int id) throws RemoteException;

    boolean cloturer(int id) throws RemoteException;

    List<Intervention> getInterventions() throws RemoteException;

    Utilisateur seConnecter(String login, String motDePasse) throws RemoteException;
}
