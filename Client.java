
import java.io.*;
import java.net.*;
import java.util.*;

class ReaderClient extends Thread {

    private BufferedReader reader;

    public ReaderClient(Socket socket) throws IOException {
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    @Override
    public void run() {
        try {
            String msg;
            while ((msg = reader.readLine()) != null) {
                System.out.println(msg);
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server.");
        } finally {
            try {
                reader.close();
            } catch (IOException e) {
            }
        }
    }
}

class WriterClient extends Thread {

    private PrintWriter writer;
    private Scanner sc;

    public WriterClient(Socket socket, String name) throws IOException {
        writer = new PrintWriter(socket.getOutputStream(), true);
        sc = new Scanner(System.in);
        writer.println(name);
    }

    @Override
    public void run() {
        while (true) {
            String msg = sc.nextLine();
            if (msg.equalsIgnoreCase("/quit")) {
                writer.println("has left the chat.");
                break;
            }
            writer.println(msg);
        }
    }
}

public class Client {

    private static final String HOST = "localhost";
    private static final int PORT = 1233;

    public static void main(String[] args) {
        try {
            Socket socket = new Socket(HOST, PORT);
            System.out.println("Connected to server.");

            Scanner sc = new Scanner(System.in);
            System.out.print("Enter your name: ");
            String name = sc.nextLine();

            new ReaderClient(socket).start();
            new WriterClient(socket, name).start();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
