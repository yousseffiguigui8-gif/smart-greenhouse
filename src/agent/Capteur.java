package agent;

import java.time.LocalDateTime;

public class Capteur {

    private String nom;           // temperature, humidite (de l'air ou du sol)
    private double valeur;        // valeur actuelle
    private double variation;     // combien la valeur peut varier selon une etape
    private boolean etat = true;  // true = bon état, false = en panne

    // Seuils et mémoire du capteur
    private double seuilMin;
    private double seuilMax;
    private boolean enAlerte = false;
    private boolean panneSignalee = false;

    private double tendance = 0;    // 0 = normal, +0.5 = monte à chaque étape, -0.5 = descend

    public Capteur(String nom, double valeur, double variation, double seuilMin, double seuilMax) {
        this.nom = nom;
        this.valeur = valeur;
        this.variation = variation;
        this.seuilMin = seuilMin;
        this.seuilMax = seuilMax;
    }

    public Capteur(String nom, double valeur, double variation) {
        this.nom = nom;
        this.valeur = valeur;
        this.variation = variation;
        this.seuilMin = 0;
        this.seuilMax = 100;
    }

    public synchronized void evoluer() {
        if (etat == false) {
            return;
        }
        valeur = valeur + (Math.random() * 2 - 1) * variation + tendance;
        if (valeur < 0) {
            valeur = 0;
        }
        if (valeur > 100) {
            valeur = 100;
        }
    }

    public synchronized String verifier(String idSerre) {
        String heure = LocalDateTime.now().withNano(0).toString();
        double v = Math.round(valeur * 10) / 10.0;

        //Le capteur en panne
        if (etat == false) {
            if (panneSignalee == false) {
                panneSignalee = true;
                return "EVENEMENT;" + idSerre + " ; ;PANNE_CAPTEUR; ; Capteur " + nom + " en panne ; " + heure;
            }
            return null;
        }

        //capteur réparé
        if (panneSignalee == true) {
            panneSignalee = false;
            return "EVENEMENT;" + idSerre + ";;RETOUR_NORMAL; Capteur " + nom + " de nouveau fonctionnel ;" + heure;
        }

        // La valeur sort des seuils
        boolean horsSeuil = (valeur < seuilMin || valeur > seuilMax);
        if (horsSeuil == true && enAlerte == false) {
            enAlerte = true;
            if (valeur > seuilMax) {
                return "EVENEMENT;" + idSerre + ";DEPASSEMENT_SEUIL;" + nom + " " + v + " > " + seuilMax + ";" + heure;
            } else {
                return "EVENEMENT;" + idSerre + ";DEPASSEMENT_SEUIL;" + nom + " " + v + " < " + seuilMin + ";" + heure;
            }
        }

        // La valeur revient entre les seuils
        if (horsSeuil == false && enAlerte == true) {
            enAlerte = false;
            return "EVENEMENT;" + idSerre + ";;RETOUR_NORMAL;;" + nom + " " + v + " revenue a la normale;" + heure;
        }

        return null;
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

    public synchronized void setTendance(double tendance) {
        this.tendance = tendance;
    }

}
