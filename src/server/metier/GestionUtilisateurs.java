package server.metier;

import common.Utilisateur;

public class GestionUtilisateurs {

    public Utilisateur seConnecter(String login, String motDePasse) {
        if (login.equals("admin") && motDePasse.equals("admin123")) {
            return new Utilisateur(login, "ADMIN");
        }
        if (login.equals("tech") && motDePasse.equals("tech123")) {
            return new Utilisateur(login, "TECHNICIEN");
        }
        return null; // identifiants incorrects
    }
}
