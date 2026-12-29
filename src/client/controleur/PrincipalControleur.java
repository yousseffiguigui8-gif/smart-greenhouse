package client.controleur;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JTable;

import client.modele.ClientRMI;
import client.modele.ExportCSV;
import client.vue.FenetrePrincipale;
import common.Alerte;
import common.Evenement;
import common.Intervention;
import common.Mesure;
import common.Serre;

// Met à jour les onglets et gère les boutons Rechercher, Afficher et Exporter.
public class PrincipalControleur {

    private FenetrePrincipale fenetre;
    private ClientRMI client;

    // Les données de la dernière actualisation
    private List<Serre> serres = new ArrayList<Serre>();
    private List<Mesure> dernieresMesures = new ArrayList<Mesure>();
    private List<Alerte> alertes = new ArrayList<Alerte>();
    private List<Intervention> interventions = new ArrayList<Intervention>();

    public PrincipalControleur(FenetrePrincipale fenetre, ClientRMI client) {
        this.fenetre = fenetre;
        this.client = client;

        fenetre.getTableauBordVue().getBoutonRechercher().addActionListener(e -> rechercher());
        fenetre.getHistoriqueVue().getBoutonAfficher().addActionListener(e -> afficherHistorique());
        fenetre.getHistoriqueVue().getBoutonExporter().addActionListener(
                e -> exporter(fenetre.getHistoriqueVue().getTableau(), "mesures.csv"));
        fenetre.getAlertesVue().getBoutonExporter().addActionListener(
                e -> exporter(fenetre.getAlertesVue().getTableauAlertes(), "alertes.csv"));
    }

    // Appelée par le thread Actualisation à chaque nouvelle lecture
    public void afficher(List<Serre> nouvellesSerres, List<Mesure> nouvellesMesures,
            List<Alerte> nouvellesAlertes, List<Evenement> evenements,
            List<Intervention> nouvellesInterventions) {

        notifierChangements(nouvellesSerres, nouvellesAlertes, nouvellesInterventions);

        serres = nouvellesSerres;
        dernieresMesures = nouvellesMesures;
        alertes = nouvellesAlertes;
        interventions = nouvellesInterventions;

        fenetre.getTableauBordVue().afficher(serres, dernieresMesures, alertes);
        fenetre.getAlertesVue().afficher(alertes, evenements);
        fenetre.getInterventionVue().afficher(interventions);
        fenetre.getHistoriqueVue().actualiserSerres(serres);
        fenetre.afficherEtatConnexion("Connecté au serveur");
    }

    public void signalerPanne() {
        fenetre.afficherEtatConnexion("Serveur injoignable, nouvel essai dans quelques secondes");
    }

    // Compare avec l'actualisation précédente.
    // Le serveur garde le même ordre dans ses listes : on compare donc case par case.
    private void notifierChangements(List<Serre> nouvellesSerres, List<Alerte> nouvellesAlertes,
            List<Intervention> nouvellesInterventions) {

        for (int i = 0; i < nouvellesSerres.size(); i++) {
            Serre serre = nouvellesSerres.get(i);
            if (i >= serres.size() || !serre.getEtat().equals(serres.get(i).getEtat())) {
                fenetre.ajouterNotification(serre.getId() + " est " + serre.getEtat());
            }
        }

        for (int i = 0; i < nouvellesAlertes.size(); i++) {
            Alerte alerte = nouvellesAlertes.get(i);
            if (i >= alertes.size() || alerte.isResolue() != alertes.get(i).isResolue()) {
                if (alerte.isResolue()) {
                    fenetre.ajouterNotification("Alerte résolue sur " + alerte.getSerreId());
                } else {
                    fenetre.ajouterNotification("ALERTE sur " + alerte.getSerreId()
                            + " : " + alerte.getMessage());
                }
            }
        }

        for (int i = 0; i < nouvellesInterventions.size(); i++) {
            Intervention intervention = nouvellesInterventions.get(i);
            if (i >= interventions.size()
                    || !intervention.getEtat().equals(interventions.get(i).getEtat())) {
                fenetre.ajouterNotification("Intervention " + intervention.getId()
                        + " : " + intervention.getEtat());
            }
        }
    }

    // Pas besoin du serveur : on réaffiche les données déjà reçues avec le nouveau filtre
    private void rechercher() {
        fenetre.getTableauBordVue().afficher(serres, dernieresMesures, alertes);
    }

    private void afficherHistorique() {
        String serreId = fenetre.getHistoriqueVue().getSerreChoisie();
        if (serreId == null) {
            fenetre.afficherMessage("Aucune serre connectée");
            return;
        }
        try {
            fenetre.getHistoriqueVue().afficher(client.getMesures(serreId));
        } catch (Exception e) {
            fenetre.afficherMessage("Serveur injoignable");
        }
    }

    private void exporter(JTable tableau, String nomFichier) {
        JFileChooser choixFichier = new JFileChooser();
        choixFichier.setSelectedFile(new File(nomFichier));
        int reponse = choixFichier.showSaveDialog(fenetre);
        if (reponse != JFileChooser.APPROVE_OPTION) {
            return;   // l'utilisateur a annulé
        }
        try {
            ExportCSV.exporter(tableau, choixFichier.getSelectedFile());
            fenetre.afficherMessage("Export terminé");
        } catch (Exception e) {
            fenetre.afficherMessage("Erreur d'export : " + e.getMessage());
        }
    }
}
