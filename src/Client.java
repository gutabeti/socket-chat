import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT)) {
            System.out.println("Connected to server.");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Thread to read messages from server
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                }
            }).start();

            Scanner sc = new Scanner(System.in);
            while (true) {
                String input = sc.nextLine();
                out.println(input);
                if (input.equalsIgnoreCase("/quit")) break;
            }
            sc.close();

        } catch (IOException e) {
            System.out.println("Could not connect: " + e.getMessage());
        }
    }
}
