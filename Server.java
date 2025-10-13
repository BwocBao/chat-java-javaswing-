
import java.io.*;
import java.net.*;
import java.util.*;

class ClientHandler extends Thread {

    private Socket socket;
    private BufferedReader reader;
    private static List<Socket> clients;
    private String name;

    public ClientHandler(Socket socket, List<Socket> clients) throws IOException {
        this.socket = socket;
        this.clients = clients;
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    @Override
    public void run() {
        try {
            name = reader.readLine();
            System.out.println(name + " has joined the chat.");

            synchronized (clients) {
                for (Socket s : clients) {
                    if (s != socket) {
                        PrintWriter writer = new PrintWriter(s.getOutputStream(), true);
                        writer.println(name + " has joined the chat.");
                    }
                }
            }

            String msg;
            while ((msg = reader.readLine()) != null) {
                System.out.println(name + ": " + msg);

                synchronized (clients) {
                    for (Socket s : clients) {
                        if (s != socket) {
                            PrintWriter writer = new PrintWriter(s.getOutputStream(), true);
                            writer.println(name + ": " + msg);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(name + " disconnected.");
        } finally {
            try {
                clients.remove(socket);
                reader.close();
                socket.close();
            } catch (Exception e) {
            }
        }
    }
}

class WriterServer extends Thread {

    private List<Socket> clients;

    public WriterServer(List<Socket> clients) {
        this.clients = clients;
    }

    @Override
    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            String msg = sc.nextLine();
            synchronized (clients) {
                for (Socket s : clients) {
                    try {
                        PrintWriter writer = new PrintWriter(s.getOutputStream(), true);
                        writer.println("Server: " + msg);
                    } catch (IOException e) {
                        System.out.println("Error sending to client " + s.getInetAddress());
                    }
                }
            }
        }
    }
}

public class Server {

    private static final int PORT = 1233;
    private static List<Socket> clients = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            new WriterServer(clients).start();

            while (true) {
                Socket socket = serverSocket.accept();
                clients.add(socket);
                System.out.println("Client " + socket.getInetAddress() + " connected.");

                new ClientHandler(socket, clients).start();
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
