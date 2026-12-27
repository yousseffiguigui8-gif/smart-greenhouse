import server.network.*;

public class TestReceptionTCP {
    public static void main(String[] args) throws Exception {
        Config config = new Config();
        TestActivite.GestionTest gestion = new TestActivite.GestionTest();
        GestionActivite activite = new GestionActivite(config, gestion);
        ServeurTCP serveur = new ServeurTCP(config, activite, gestion);
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::close));
        serveur.run();
    }
}
