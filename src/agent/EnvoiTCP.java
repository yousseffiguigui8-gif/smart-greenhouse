package agent;

import java.io.PrintWriter;
import java.net.Socket;

public class EnvoiTCP implements Runnable {

    private String IDserre;
    private String nom;
    private String site;
    private double surface;
    private FileEvents file;
    private String adresseServeur;
    private int port;
    private Scenario scenario;

    public EnvoiTCP(String IDserre, String nom, String site, double surface,
            FileEvents file, String adresseServeur, int port) {
        this.IDserre = IDserre;
        this.nom = nom;
        this.site = site;
        this.surface = surface;
        this.file = file;
        this.adresseServeur = adresseServeur;
        this.port = port;
    }

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Override
    public void run() {
        try {
            Socket socket = new Socket(adresseServeur, port);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            System.out.println("TCP; Connected au serveur " + adresseServeur + ":" + port
            );

            String identification = "IDENTIFICATION;" + IDserre + ";" + nom + ";" + site + ";" + surface;
            out.println(identification);
            System.out.println("[TCP] Envoye : " + identification);
            while (true) {
                String event = file.retirer();
                while (scenario != null && scenario.isCoupure()) {
                    Thread.sleep(500);
                }
                out.println(event);
                System.out.println("TCP Envoye : " + event);
            }
        } catch (Exception e) {
            System.out.println("TCP error " + e.getMessage());
        }
    }

}
