import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private final int serverPort;
    private final ServerSocket serverSocket;

    private Client arduinoClient;
    private Client phoneClient;

    public Server(int serverPort) throws IOException {
        this.serverPort = serverPort;
        this.serverSocket = new ServerSocket(serverPort);

        System.out.println("Server is listening for arduino on port " + this.serverPort);
        Socket arduinoSocket = serverSocket.accept();
        arduinoClient = new Client(arduinoSocket);
        System.out.println("Arduino is connected!");
        Thread arduinoThread = new Thread(arduinoClient, "Arduino-Client");
        arduinoThread.start();

        System.out.println("Server is listening for phone on port " + this.serverPort);
        Socket phoneSocket = serverSocket.accept();
        phoneClient = new Client(phoneSocket);
        System.out.println("Phone is connected");
        Thread phoneThread = new Thread(phoneClient, "Phone-Client");
        phoneThread.start();

        while (true) {
            String message = arduinoClient.getMessage();
            arduinoClient.sendMessage("ok");
            phoneClient.sendMessage(message);
        }
    }
}
