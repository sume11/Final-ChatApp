import java.io.*;
import java.net.Socket;

public class Client {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    public Client(String host, int port) throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true); // autoflush
    }
    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    public BufferedReader getReader() {
        return reader;
    }

    public void closeConnection() {
        try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        if (writer != null) writer.close();
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}

        reader = null;
        writer = null;
        socket = null;
    }
}
