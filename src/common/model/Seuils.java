package common.model;

import java.io.Serializable;

public record Seuils(
    double temperatureMin,
    double temperatureMax,
    double humiditeAirMin,
    double humiditeAirMax,
    double humiditeSolMin,
    double humiditeSolMax
) implements Serializable {}
