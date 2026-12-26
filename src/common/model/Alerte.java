package common.model;

import java.io.Serializable;

public record Alerte(
    String id,
    String serreId,
    String message,
    String timestamp,
    boolean resolue
) implements Serializable {}
