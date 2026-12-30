package common;

import java.io.Serializable;

public class Intervention implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String serreId;
    private String description;
    private String equipe;
    private String etat = "CREEE";

    public Intervention(int id, String serreId, String description) {
        this.id = id;
        this.serreId = serreId;
        this.description = description;
    }

    public Intervention(int id, String serreId, String description,String equipe,String etat) {
        this.id = id;
        this.serreId = serreId;
        this.description = description;
        this.etat = etat;
        this.equipe = equipe ;
    }

    public int getId() { return id; }
    public String getEquipe() { return equipe; }
    public String getEtat() { return etat; }
    public void setEquipe(String equipe) { this.equipe = equipe; }
    public void setEtat(String etat) { this.etat = etat; }
    public String getSerreId() { return serreId; }
    public String getDescription() { return description; }

    public String toString() {
        return id + " | " + serreId + " | " + description + " | " + equipe + " | " + etat;
    }
}
