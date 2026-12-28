package common;

import java.io.Serializable;

public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;
    private String login;
    private String role; // "ADMIN" ou "TECHNICIEN"

    public Utilisateur(String login, String role) {
        this.login = login;
        this.role = role;
    }

    public String getLogin() { return login; }
    public String getRole() { return role; }
}
