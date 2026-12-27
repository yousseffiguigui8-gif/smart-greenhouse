package common;

import java.io.Serializable;

public class Mesure implements Serializable {
    private String serreId;
    private double temperature;
    private double humiditeAir;
    private double humiditeSol;
    private String timestamp;

    public Mesure(String serreId, double temperature, double humiditeAir,
            double humiditeSol, String timestamp) {
        this.serreId = serreId;
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
        this.timestamp = timestamp;
    }

    public String getSerreId() {
        return serreId;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getHumiditeAir() {
        return humiditeAir;
    }

    public double getHumiditeSol() {
        return humiditeSol;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String toString() {
        return serreId
                + " | " + temperature
                + " | " + humiditeAir
                + " | " + humiditeSol
                + " | " + timestamp;
    }
}
