import server.network.Config;
import server.network.ServeurCentral;

public class TestServeur {
    public static void main(String[] args) throws Exception {
        Config config = args.length == 0 ? new Config() : new Config(java.nio.file.Path.of(args[0]));
        ServeurCentral serveur = new ServeurCentral(config, new TestActivite.GestionTest());
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::close));
        serveur.demarrer();
    }
}
