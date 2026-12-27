import server.network.*;

public class TestReceptionUDP {
    public static void main(String[] args) throws Exception {
        Config config = new Config();
        TestActivite.GestionTest gestion = new TestActivite.GestionTest();
        GestionActivite activite = new GestionActivite(config, gestion);
        ReceptionUDP serveur = new ReceptionUDP(config, activite, new GestionAlertes(config, gestion), gestion);
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::close));
        serveur.run();
    }
}
