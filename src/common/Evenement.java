package common;

import java.io.Serializable;

public class Evenement implements Serializable {
    private String serreId;
    private String type;
    private String description;
    private String timestamp;

    public Evenement(String serreId, String type, String description,
            String timestamp) {
        this.serreId = serreId;
        this.type = type;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getSerreId() {
        return serreId;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String toString() {
        return serreId
                + " | " + type
                + " | " + description
                + " | " + timestamp;
    }
}
