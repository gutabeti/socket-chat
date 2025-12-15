import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 12345;
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket sock = serverSocket.accept();
                ClientHandler handler = new ClientHandler(sock);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcast(String msg, ClientHandler from) {
        for (ClientHandler ch : clients) {
            if (ch != from) ch.send(msg);
        }
    }

    public static void remove(ClientHandler ch) {
        clients.remove(ch);
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String name;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                out.println("Enter your name:");
                name = in.readLine();
                if (name == null || name.isEmpty()) name = "Anonymous";

                System.out.println(name + " joined.");
                broadcast(name + " joined.", this);

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equalsIgnoreCase("/quit")) break;
                    broadcast(name + ": " + line, this);
                }

            } catch (Exception e) {
            } finally {
                try { socket.close(); } catch (Exception ignored) {}
                System.out.println(name + " left.");
                broadcast(name + " left.", this);
                remove(this);
            }
        }

        void send(String msg) {
            out.println(msg);
        }
    }
}
