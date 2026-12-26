package common.model;

import common.enums.EtatSerre;
import java.io.Serializable;

public record Serre(
    String id,
    String nom,
    String site,
    double surface,
    EtatSerre etat,
    String derniereConnexion
) implements Serializable {}
