package common;

import java.io.Serializable;

public class Alerte implements Serializable {
    private String id;
    private String capteur;

    private String serreId;
    private String message;
    private String timestamp;
    private boolean resolue;

    public Alerte(String id, String serreId, String capteur, String message, String timestamp, boolean resolue) {
        this.capteur = capteur;
        this.id = id;
        this.serreId = serreId;
        this.message = message;
        this.timestamp = timestamp;
        this.resolue = resolue;
    }

    public String getCapteur() {
        return capteur;
    }

    public String getId() {
        return id;
    }

    public String getSerreId() {
        return serreId;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public boolean isResolue() {
        return resolue;
    }

    public String toString() {
        return id
                + " | " + serreId
                + " | " + message
                + " | " + timestamp
                + " | " + resolue;
    }
}
