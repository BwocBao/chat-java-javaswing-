
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class ClientGUI extends JFrame {

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private String name;

    public ClientGUI(String host, int port) {
        name = JOptionPane.showInputDialog(this, "Enter your name", "Login", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your name is invalid!");
            System.exit(0);
        }

        setTitle("Chat Client - " + name);
        UIManager.put("Label.font", new Font("Segoe UI Emoji", Font.PLAIN, 13));
        UIManager.put("TextArea.font", new Font("Segoe UI Emoji", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Segoe UI Emoji", Font.PLAIN, 13));

        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(25, 25, 25));

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(25, 25, 25));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(20, 20, 20));

        inputField = new JTextField();
        inputField.setBackground(new Color(40, 40, 40));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 255));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        try {
            socket = new Socket(host, port);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            writer.println(name);
            addMessage("Successfully connected to server!", false);
        } catch (IOException e) {
            addMessage("Failed to connect to server!", false);
            return;
        }

        new Thread(() -> {
            try {
                String msg;
                while ((msg = reader.readLine()) != null) {
                    if (!msg.startsWith(name + ":")) {
                        addMessage(msg, false);
                    }
                }
            } catch (IOException e) {
                addMessage("Disconnected from server.", false);
            }
        }).start();

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (!msg.isEmpty()) {
            writer.println(msg);
            addMessage(name + ": " + msg, true);
            inputField.setText("");
        }
    }

    private void addMessage(String text, boolean isMine) {
        JPanel msgPanel = new JPanel();
        msgPanel.setLayout(new BorderLayout());
        msgPanel.setBackground(isMine ? new Color(0, 120, 255) : new Color(60, 60, 60));
        msgPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JTextArea msgLabel = new JTextArea(text);
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msgLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
        msgLabel.setForeground(Color.WHITE);
        msgLabel.setLineWrap(true);
        msgLabel.setWrapStyleWord(true);
        msgLabel.setEditable(false);
        msgLabel.setOpaque(false);

        String time = new SimpleDateFormat("HH:mm").format(new Date());
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        timeLabel.setForeground(new Color(180, 180, 180));
        timeLabel.setHorizontalAlignment(isMine ? SwingConstants.RIGHT : SwingConstants.LEFT);

        msgPanel.add(msgLabel, BorderLayout.CENTER);
        msgPanel.add(timeLabel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new FlowLayout(isMine ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setBackground(new Color(25, 25, 25));
        wrapper.add(msgPanel);

        chatPanel.add(wrapper);
        chatPanel.revalidate();
        chatPanel.repaint();

        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        SwingUtilities.invokeLater(() -> vertical.setValue(vertical.getMaximum()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClientGUI client = new ClientGUI("localhost", 1233);
            client.setVisible(true);
        });
    }
}
