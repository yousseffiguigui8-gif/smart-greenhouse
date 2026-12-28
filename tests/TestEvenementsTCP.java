import agent.Capteur;

public class TestEvenementsTCP {

    public static void verifier(String message, String type) {

        if (message == null) {
            throw new AssertionError("Aucun evenement recu");
        }

        String[] champs = message.split(";", -1);

        if (champs.length != 5 || !champs[2].equals(type)) {
            throw new AssertionError("Format incorrect");
        }

        System.out.println(message);
    }

    public static void main(String[] args) {

        Capteur c = new Capteur("temperature", 20, 0, 0, 35);

        // Panne du capteur
        c.setEtat(false);
        verifier(c.verifier("SERRE_01"), "PANNE_CAPTEUR");

        // Reparation
        c.setEtat(true);
        verifier(c.verifier("SERRE_01"), "RETOUR_NORMAL");

        // Depassement du seuil
        c.setTendance(20);
        c.evoluer();
        verifier(c.verifier("SERRE_01"), "DEPASSEMENT_SEUIL");

        // Retour a la normale
        c.setTendance(-15);
        c.evoluer();
        verifier(c.verifier("SERRE_01"), "RETOUR_NORMAL");

        System.out.println("Test evenements OK");
    }
}