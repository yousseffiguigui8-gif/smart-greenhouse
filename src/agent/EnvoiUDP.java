package agent;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.LocalDateTime;

public class EnvoiUDP implements Runnable {

    private String IDserre;
    private Capteur temperature;
    private Capteur humiditeAir;
    private Capteur humiditeSol;
    private String adresseServeur;
    private int port;
    private int periode;
    private Scenario scenario;

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    public EnvoiUDP(String IDserre, Capteur temperature, Capteur humiditeAir, Capteur humiditeSol,
            String adresseServeur, int port, int periode) {
        this.IDserre = IDserre;
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
        this.adresseServeur = adresseServeur;
        this.port = port;
        this.periode = periode;
    }

    @Override
    public void run() {
        try {
            InetAddress adresse = InetAddress.getByName(adresseServeur);
            DatagramSocket socket = new DatagramSocket();

            while (true) {
                String message = "MESURE;" + IDserre + ";"
                        + Math.round(temperature.getValeur() * 10) / 10.0 + ";"
                        + Math.round(humiditeAir.getValeur() * 10) / 10.0 + ";"
                        + Math.round(humiditeSol.getValeur() * 10) / 10.0 + ";"
                        + LocalDateTime.now().withNano(0);
                byte[] donnees = message.getBytes();
                DatagramPacket paquet = new DatagramPacket(donnees, donnees.length, adresse, port);

                if (scenario != null && scenario.isCoupure()) {
                    System.out.print("UDP; coupure du reseau, pas de mesure envoye ");
                } else {
                    socket.send(paquet);
                    System.out.println("UDP envoye : " + message);

                }

                Thread.sleep(periode);
            }
        } catch (Exception e) {
            System.out.println("UDP erreur : " + e.getMessage());
        }
    }

}
