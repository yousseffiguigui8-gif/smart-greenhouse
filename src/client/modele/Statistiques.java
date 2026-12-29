package client.modele;

import java.util.List;

// Calcule le minimum, le maximum et la moyenne d'une liste de valeurs.
public class Statistiques {

    private double min;
    private double max;
    private double moyenne;

    // La liste doit contenir au moins une valeur
    public Statistiques(List<Double> valeurs) {
        min = valeurs.get(0);
        max = valeurs.get(0);
        double somme = 0;

        for (int i = 0; i < valeurs.size(); i++) {
            double valeur = valeurs.get(i);
            if (valeur < min) {
                min = valeur;
            }
            if (valeur > max) {
                max = valeur;
            }
            somme = somme + valeur;
        }
        moyenne = somme / valeurs.size();
        moyenne = Math.round(moyenne * 10) / 10.0;   // un seul chiffre après la virgule
    }

    public String toString() {
        return "min " + min + "    max " + max + "    moyenne " + moyenne;
    }
}
