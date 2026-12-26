package common.model;

import common.enums.TypeEvenement;
import java.io.Serializable;

public record Evenement(
    String serreId,
    TypeEvenement type,
    String description,
    String timestamp
) implements Serializable {}
