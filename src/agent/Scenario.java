package agent;

public class Scenario implements Runnable {

    private String type;       // NORMAL, CANICULE, SECHERESSE, PANNE_CAPTEUR ou COUPURE_RESEAU
    private int debut;         // dans combien de secondes le scénario commence
    private int duree;         // duree en secondes du scenario

    private Capteur temperature;
    private Capteur humiditeAir;
    private Capteur humiditeSol;

    private boolean coupure = false;

    public Scenario(String type, int debut, int duree,
            Capteur temperature, Capteur humiditeAir, Capteur humiditeSol) {
        this.type = type;
        this.debut = debut;
        this.duree = duree;
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
    }

    public synchronized boolean isCoupure() {
        return coupure;
    }

    private synchronized void setCoupure(boolean coupure) {
        this.coupure = coupure;
    }

    private void attendre(int secondes) throws InterruptedException {
        Thread.sleep(secondes * 1000);
    }

    @Override
    public void run() {
        if (type.equals("NORMAL")) {
            return;
        }
        try {
            attendre(debut);
            System.out.println("SCENARIO,  Début : " + type);

            if (type.equals("CANICULE")) {
                temperature.setTendance(0.6);
                attendre(duree);
                System.out.println("SCENARIO,  fin de la canicule");
                temperature.setTendance(-0.6);
                attendre(duree);
                temperature.setTendance(0);

            } else if (type.equals("SECHERESSE")) {
                humiditeSol.setTendance(-0.8);
                humiditeAir.setTendance(-0.3);
                attendre(duree);
                System.out.println("SCENARIO fin de la sécheresse");
                humiditeSol.setTendance(0.8);
                humiditeAir.setTendance(0.3);
                attendre(duree);
                humiditeSol.setTendance(0);
                humiditeAir.setTendance(0);

            } else if (type.equals("PANNE_CAPTEUR")) {
                humiditeSol.setEtat(false);
                attendre(duree);
                humiditeSol.setEtat(true);

            } else if (type.equals("COUPURE_RESEAU")) {
                setCoupure(true);
                attendre(duree);
                setCoupure(false);
            }

            System.out.println("SCENARIO Fin : " + type);
        } catch (InterruptedException e) {
            return;
        }
    }
}
