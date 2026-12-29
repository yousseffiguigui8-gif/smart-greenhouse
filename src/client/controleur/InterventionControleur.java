package client.controleur;

import java.util.List;

import javax.swing.JOptionPane;

import client.modele.ClientRMI;
import client.vue.FenetrePrincipale;
import client.vue.InterventionVue;
import common.Serre;

// Gère les quatre boutons de l'onglet Interventions.
public class InterventionControleur {

    private FenetrePrincipale fenetre;
    private InterventionVue vue;
    private ClientRMI client;
    private String[] equipes;

    public InterventionControleur(FenetrePrincipale fenetre, ClientRMI client, String[] equipes) {
        this.fenetre = fenetre;
        this.vue = fenetre.getInterventionVue();
        this.client = client;
        this.equipes = equipes;

        vue.getBoutonCreer().addActionListener(e -> creer());
        vue.getBoutonAffecter().addActionListener(e -> affecter());
        vue.getBoutonPrendreEnCharge().addActionListener(e -> prendreEnCharge());
        vue.getBoutonCloturer().addActionListener(e -> cloturer());
    }

    private void creer() {
        try {
            List<Serre> serres = client.getSerres();
            if (serres.size() == 0) {
                fenetre.afficherMessage("Aucune serre connectée");
                return;
            }
            String[] identifiants = new String[serres.size()];
            for (int i = 0; i < serres.size(); i++) {
                identifiants[i] = serres.get(i).getId();
            }

            String serreId = choisir("Quelle serre ?", identifiants);
            if (serreId == null) {
                return;   // l'utilisateur a annulé
            }
            String description = JOptionPane.showInputDialog(fenetre, "Description du problème");
            if (description == null || description.trim().equals("")) {
                return;
            }
            client.creerIntervention(serreId, description);
            actualiserListe();
        } catch (Exception e) {
            fenetre.afficherMessage("Serveur injoignable");
        }
    }

    private void affecter() {
        int numero = vue.getNumeroChoisi();
        if (numero == -1) {
            fenetre.afficherMessage("Choisissez d'abord une intervention");
            return;
        }
        String equipe = choisir("Quelle équipe ?", equipes);
        if (equipe == null) {
            return;
        }
        try {
            boolean accepte = client.affecter(numero, equipe);
            if (accepte == false) {
                fenetre.afficherMessage("Refusé : équipe occupée ou intervention déjà affectée");
            }
            actualiserListe();
        } catch (Exception e) {
            fenetre.afficherMessage("Serveur injoignable");
        }
    }

    private void prendreEnCharge() {
        int numero = vue.getNumeroChoisi();
        if (numero == -1) {
            fenetre.afficherMessage("Choisissez d'abord une intervention");
            return;
        }
        try {
            boolean accepte = client.prendreEnCharge(numero);
            if (accepte == false) {
                fenetre.afficherMessage("Refusé : l'intervention doit être AFFECTEE");
            }
            actualiserListe();
        } catch (Exception e) {
            fenetre.afficherMessage("Serveur injoignable");
        }
    }

    private void cloturer() {
        int numero = vue.getNumeroChoisi();
        if (numero == -1) {
            fenetre.afficherMessage("Choisissez d'abord une intervention");
            return;
        }
        try {
            boolean accepte = client.cloturer(numero);
            if (accepte == false) {
                fenetre.afficherMessage("Refusé : l'intervention doit être EN_COURS");
            }
            actualiserListe();
        } catch (Exception e) {
            fenetre.afficherMessage("Serveur injoignable");
        }
    }

    // Affiche tout de suite le résultat, sans attendre les 3 secondes
    private void actualiserListe() throws Exception {
        vue.afficher(client.getInterventions());
    }

    // Petite fenêtre avec une liste de choix. Renvoie null si on annule.
    private String choisir(String question, String[] choix) {
        return (String) JOptionPane.showInputDialog(fenetre, question, "Choix",
                JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
    }
}
