package common;

import java.io.Serializable;

public class Serre implements Serializable {
    private String id;
    private String nom;
    private String site;
    private double surface;
    private String etat;
    private String derniereConnexion;

    public Serre(String id, String nom, String site,
            double surface, String etat, String derniereConnexion) {
        this.id = id;
        this.nom = nom;
        this.site = site;
        this.surface = surface;
        this.etat = etat;
        this.derniereConnexion = derniereConnexion;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getSite() {
        return site;
    }

    public double getSurface() {
        return surface;
    }

    public String getEtat() {
        return etat;
    }

    public String getDerniereConnexion() {
        return derniereConnexion;
    }

    public String toString() {
        return id
                + " | " + nom
                + " | " + site
                + " | " + surface
                + " | " + etat
                + " | " + derniereConnexion;
    }
}
