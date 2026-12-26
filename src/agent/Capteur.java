package agent;

public class Capteur {

    private String nom;  // temperature , humidite (de l'air ou du sol)
    private double valeur; //sa valeur actuelle
    private double variation; //combien la valeur peut elle varié etape par etape
    private boolean etat = true; // 1 = bon etat, 0 = enn panne

    public Capteur(String nom, double valeur, double variation) {
        this.nom = nom;
        this.valeur = valeur;
        this.variation = variation;
    }

    public synchronized void evoluer() {
        if (etat == false) {
            return;
        }
        valeur = valeur + (Math.random() * 2 - 1) * variation;
        if (valeur < 0) {
            valeur = 0;
        }
        if (valeur > 100) {
            valeur = 100;

        }

    }

    public synchronized double getValeur() {
        return valeur;
    }

    public synchronized boolean getEtat() {
        return etat;
    }

    public synchronized void setEtat(boolean etat) {
        this.etat = etat;
    }

    public String getNom() {
        return nom;
    }
}
