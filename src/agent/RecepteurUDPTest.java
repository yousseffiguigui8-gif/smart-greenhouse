package agent;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class RecepteurUDPTest {

    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5000);
        byte[] buffer = new byte[1024];
        System.out.println("\n recepteur UDP attend sur le port \n");

        while (true) {
            DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
            socket.receive(paquet);
            String message = new String(paquet.getData(), 0, paquet.getLength());
            System.out.println("Recu : " + message);
        }
    }
}
