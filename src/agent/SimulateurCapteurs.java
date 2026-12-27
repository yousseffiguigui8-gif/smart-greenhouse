package agent;

public class SimulateurCapteurs implements Runnable {

    private Capteur temperature;
    private Capteur humiditeSol;
    private Capteur humiditeAir;
    private String idSerre;
    private FileEvents file;

    public SimulateurCapteurs(Capteur temperature, Capteur humiditeAir, Capteur humiditeSol) {
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
    }

    public SimulateurCapteurs(Capteur temperature, Capteur humiditeAir, Capteur humiditeSol,
            String idSerre, FileEvents file) {
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
        this.idSerre = idSerre;
        this.file = file;
    }

    private void detecter(Capteur c) {
        String event = c.verifier(idSerre);
        if (event != null) {
            file.ajouter(event);
        }
    }

    @Override
    public void run() {
        while (true) {
            temperature.evoluer();
            humiditeAir.evoluer();
            humiditeSol.evoluer();

            if (file != null) {
                detecter(temperature);
                detecter(humiditeAir);
                detecter(humiditeSol);
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }

        }
    }
}
