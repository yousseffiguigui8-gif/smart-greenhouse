package agent;

import java.util.LinkedList;

public class FileEvents {

    private LinkedList<String> q = new LinkedList<String>();

    public synchronized void ajouter(String event) {
        q.add(event);
        notify();
    }

    public synchronized String retirer() throws InterruptedException {
        while (q.size() == 0) {
            wait();
        }
        return q.remove(0);
    }
}
