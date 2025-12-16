import java.awt.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.text.*;

public class ChatGUI extends JFrame {
    private JTextPane chatArea;
    private JTextField messageTextField;
    private JButton sendButton;
    private PrintWriter out;
    private BufferedReader in;
    private Socket socket;
    private String username;

    public ChatGUI() {
        username = JOptionPane.showInputDialog(this, "Enter your name:");
        if (username == null || username.trim().isEmpty()) {
            username = "Anonymous";
        }
        chatArea = new JTextPane();
        chatArea.setEditable(false);
        chatArea.setBackground(new Color(30, 30, 30));
        chatArea.setFont(new Font("Arial", Font.PLAIN, 16));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.getViewport().setBackground(new Color(30, 30, 30));
        messageTextField = new JTextField();
        messageTextField.setBackground(new Color(50, 50, 50));
        messageTextField.setForeground(Color.WHITE);
        messageTextField.setCaretColor(Color.WHITE);
        messageTextField.setFont(new Font("Arial", Font.PLAIN, 16));
        messageTextField.setColumns(25);
        messageTextField.setPreferredSize(new Dimension(400, 30));
        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Arial", Font.BOLD, 14));
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messageTextField.setPreferredSize(new Dimension(0, 40));
       sendButton.setPreferredSize(new Dimension(90, 40));

        panel.add(messageTextField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(panel, BorderLayout.SOUTH);
        getContentPane().setBackground(new Color(45, 45, 45));

        setTitle("My ChatApp - " + username);
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
        try {
            socket = new Socket("localhost", 1234);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            new Thread(() -> {
                String message;
                try {
                    while ((message = in.readLine()) != null) {
                        appendMessage(message);
                    }
                } catch (IOException e) {
                    appendMessage("Connection closed.");
                }
            }).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to connect to server");
            System.exit(0);
        }

        sendButton.addActionListener(e -> sendMessage());
        messageTextField.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {
        String message = messageTextField.getText().trim();
        if (!message.isEmpty()) {
            out.println(username + ": " + message);
            messageTextField.setText("");
        }
    }

    private void appendMessage(String message) {
        StyledDocument doc = chatArea.getStyledDocument();
        Style style = chatArea.addStyle("Style", null);

        if (message.startsWith(username + ":")) {
            StyleConstants.setForeground(style, new Color(0, 200, 255));
        } else {
            StyleConstants.setForeground(style, new Color(180, 180, 180)); 
        }

        try {
            doc.insertString(doc.getLength(), message + "\n", style);
            chatArea.setCaretPosition(doc.getLength());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatGUI::new);
    }
}
