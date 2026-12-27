import server.network.Config;
import server.network.ReceptionUDP;

public class TestReceptionUDP {

    public static void main(String[] args) throws Exception {

        Config config = new Config();

        ReceptionUDP reception = new ReceptionUDP(config);

        Thread udp = new Thread(reception);

        udp.start();
    }
}