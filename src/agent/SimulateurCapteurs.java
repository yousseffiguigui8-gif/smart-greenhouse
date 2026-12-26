package agent;

public class SimulateurCapteurs implements Runnable {

    private Capteur temperature;
    private Capteur humiditeSol;
    private Capteur humiditeAir;

    public SimulateurCapteurs(Capteur temperature, Capteur humiditeAir, Capteur humiditeSol) {
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
    }

    @Override
    public void run() {
        while (true) {
            temperature.evoluer();
            humiditeAir.evoluer();
            humiditeSol.evoluer();
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }

        }
    }
}
