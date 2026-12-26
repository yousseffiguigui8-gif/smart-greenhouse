package agent;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class ServeurTCPTest {

    public static void main(String[] args) throws Exception {
        ServerSocket serveur = new ServerSocket(5001);
        System.out.println("Serveur TCP attend sur le port 5001");

        Socket client = serveur.accept();
        System.out.println("un agent s'est connecte.");
        Scanner in = new Scanner(client.getInputStream());
        while (in.hasNextLine()) {
            System.out.println("Recu : " + in.nextLine());
        }
        System.out.println("Agent deconnected");
    }
}
