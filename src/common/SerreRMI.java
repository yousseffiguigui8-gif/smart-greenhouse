package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface SerreRMI extends Remote {

    List<Serre> getSerres() throws RemoteException;

    List<Mesure> getMesures(String serreId) throws RemoteException;

    List<Alerte> getAlertes() throws RemoteException;

    List<Evenement> getEvenements() throws RemoteException;
}
