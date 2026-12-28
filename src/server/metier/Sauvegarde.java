package server.metier;

import java.io.*;

public class Sauvegarde {

    public static void ecrire(String fichier, Object donnees) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
            out.writeObject(donnees);
        } catch (Exception e) {
            System.out.println("Erreur de sauvegarde : " + e.getMessage());
        }
    }

    public static Object lire(String fichier, Object parDefaut) {
        if (!new File(fichier).exists()) return parDefaut;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
            return in.readObject();
        } catch (Exception e) {
            System.out.println("Erreur de lecture : " + e.getMessage());
            return parDefaut;
        }
    }
}
