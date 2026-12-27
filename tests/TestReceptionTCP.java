import server.network.Config;
import server.network.ServeurTCP;

public class TestReceptionTCP {

    public static void main(String[] args) throws Exception {

        Config config = new Config();

        ServeurTCP serveur = new ServeurTCP(config);

        Thread tcp = new Thread(serveur);

        tcp.start();
    }
}