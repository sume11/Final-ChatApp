import java.io.*;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private final Set<ClientHandler> clientHandlers;
    private volatile boolean running = true;

    public ClientHandler(Socket socket, Set<ClientHandler> clientHandlers) {
        this.socket = socket;
        this.clientHandlers = clientHandlers;
        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true); // autoflush
        } catch (IOException e) {
            System.out.println("Failed to create I/O streams: " + e.getMessage());
            closeEverything();
        }
    }

    @Override
    public void run() {
        if (reader == null || writer == null) {
            closeEverything();
            return;
        }

        try {
            String message;
            while (running && (message = reader.readLine()) != null) {
                broadcastMessage(message);
            }
        } catch (IOException e) {
            // client disconnected
        } finally {
            closeEverything();
        }
    }
    private void broadcastMessage(String message) {
        for (ClientHandler client : clientHandlers) {
            client.sendRawMessage(message);
        }
    }

    public void sendRawMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    public void closeEverything() {
        running = false;
        try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        if (writer != null) writer.close();
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}

        if (clientHandlers != null) {
            clientHandlers.remove(this);
        }
    }
}
