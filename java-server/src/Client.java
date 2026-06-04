import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client implements Runnable {

    private final Socket clientSocket;
    private BufferedReader clientReader;
    private PrintWriter clientSender;

    public Client(Socket socket) throws IOException {
        clientSocket = socket;
        clientReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        clientSender = new PrintWriter(clientSocket.getOutputStream(), true);
    }

    @Override
    public void run() {
        // Streams are initialized in the constructor. The class remains Runnable
        // because the original server starts a thread per connected client.
    }

    public String listen() {
        return getMessage();
    }

    public String getMessage() {
        try {
            String message = clientReader.readLine();
            System.out.println(message);
            return message == null ? "" : message;
        } catch (IOException e) {
            System.err.println("Could not read client message: " + e.getMessage());
            return "";
        }
    }

    public void sendMessage(String message) {
        try {
            clientSender.println(message);
            System.out.println("Sent:" + message);
        } catch (Exception e) {
            System.err.println("Could not send client message: " + e.getMessage());
        }
    }
}
