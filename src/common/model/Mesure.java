package common.model;

import java.io.Serializable;

public record Mesure(
    String serreId,
    double temperature,
    double humiditeAir,
    double humiditeSol,
    String timestamp
) implements Serializable {}
