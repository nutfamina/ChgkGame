package client;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

public class GameGUI extends JFrame {

    private JTextArea chatArea;
    private JTextField chatInput;
    private JButton sendButton;
    private JLabel questionLabel;
    private JLabel scoreLabel;
    private JLabel statusLabel;
    private JList<String> playerList;
    private DefaultListModel<String> playerListModel;

    private TimerPanel timerPanel;

    private JPanel votePanel;
    private JButton yesButton;
    private JButton noButton;

    private GameClient gameClient;
    private String playerName;

    private JButton startButton;

    public GameGUI(String playerName) {
        this.playerName = playerName;

        setTitle("ЧГК Онлайн - " + playerName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout(10, 10));

        gameClient = new GameClient(playerName, this);

        createComponents();
        connectToServer();
        setVisible(true);
    }

    private void createComponents() {

        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // вопрос
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);

        //список
        JPanel rightPanel = createRightPanel();
        add(rightPanel, BorderLayout.EAST);

        //чат
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        createVotePanel();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(127, 43, 138, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(127, 43, 138));

        scoreLabel = new JLabel(playerName + ": 0 очков");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        scoreLabel.setForeground(Color.WHITE);

        statusLabel = new JLabel("Статус: Ожидание игры");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setForeground(Color.WHITE);

        infoPanel.add(scoreLabel);
        infoPanel.add(Box.createHorizontalStrut(20));
        infoPanel.add(statusLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(213, 112, 226));

        startButton = new JButton(" Начать игру");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setBackground(new Color(127, 43, 138));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createRaisedBevelBorder());

        startButton.addActionListener(e -> {
            gameClient.sendStartGame();
            startButton.setVisible(false);
            startButton.setText("Игра начата");
            statusLabel.setText("Статус: Игра идет");
        });

        buttonPanel.add(startButton);

        panel.add(infoPanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(127, 43, 138), 2),
                "ВОПРОС",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(127, 43, 138)
        ));
        questionPanel.setBackground(Color.WHITE);

        questionLabel = new JLabel("<html><div style='text-align: center; padding: 20px; font-size: 16px;'>"
                + "Ожидайте вопрос от сервера...</div></html>",
                SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        questionPanel.add(questionLabel, BorderLayout.CENTER);


        timerPanel = new TimerPanel();

        panel.add(questionPanel, BorderLayout.CENTER);
        panel.add(timerPanel, BorderLayout.SOUTH);

        return panel;
    }


    class TimerPanel extends JPanel {
        private int timeLeft = 60;
        private int maxTime = 60;
        private Color timerColor = Color.GREEN;
        private Timer animationTimer;

        public TimerPanel() {
            setPreferredSize(new Dimension(300, 180));
            setBackground(new Color(240, 248, 255));
            setBorder(BorderFactory.createTitledBorder("ТАЙМЕР"));

            animationTimer = new Timer(33, e -> repaint());
            animationTimer.start();
        }

        public void setTime(int time) {
            this.timeLeft = time;
            updateColor();
        }

        private void updateColor() {
            double progress = (double) timeLeft / maxTime;
            if (progress > 0.5) timerColor = Color.GREEN;
            else if (progress > 0.25) timerColor = Color.PINK;
            else timerColor = Color.RED;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;
            int radius = Math.min(width, height) / 2 - 30;

            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setStroke(new BasicStroke(8));
            g2d.drawOval(centerX - radius, centerY - radius,
                    radius * 2, radius * 2);

            double angle = 360.0 * (1.0 - (double) timeLeft / maxTime);
            g2d.setColor(timerColor);
            g2d.fill(new Arc2D.Double(centerX - radius, centerY - radius,
                    radius * 2, radius * 2,
                    90, -angle, Arc2D.PIE));

            g2d.setColor(getBackground());
            int innerRadius = radius - 20;
            g2d.fillOval(centerX - innerRadius, centerY - innerRadius,
                    innerRadius * 2, innerRadius * 2);


            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 28));

            String timeText = timeLeft + " сек";
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(timeText);
            int textHeight = fm.getHeight();

            g2d.drawString(timeText,
                    centerX - textWidth / 2,
                    centerY + textHeight / 4);


            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.drawString("до ответа", centerX - 30, centerY + 40);
        }

        public void stopAnimation() {
            if (animationTimer != null) {
                animationTimer.stop();
            }
        }
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(246, 142, 255), 2),
                "ИГРОКИ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(246, 142, 255)
        ));
        panel.setPreferredSize(new Dimension(250, 0));

        playerListModel = new DefaultListModel<>();
        playerList = new JList<>(playerListModel);
        playerList.setFont(new Font("Arial", Font.PLAIN, 14));
        playerList.setBackground(new Color(240, 248, 255));

        JScrollPane scrollPane = new JScrollPane(playerList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(213, 112, 226), 2),
                "ЧАТ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(213, 112, 226)
        ));

        chatArea = new JTextArea(8, 50);
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        chatArea.setBackground(new Color(255, 255, 255));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        chatInput = new JTextField();
        chatInput.setFont(new Font("Arial", Font.PLAIN, 14));

        sendButton = new JButton("Отправить");
        sendButton.setFont(new Font("Arial", Font.BOLD, 12));
        sendButton.setBackground(new Color(127, 43, 138));
        sendButton.setForeground(Color.PINK);
        sendButton.setFocusPainted(false);

        chatInput.addActionListener(e -> sendChatMessage());
        sendButton.addActionListener(e -> sendChatMessage());

        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void createVotePanel() {
        votePanel = new JPanel(new GridBagLayout());
        votePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 20, 60), 2),
                "ВАШ ОТВЕТ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(220, 20, 60)
        ));
        votePanel.setBackground(new Color(255, 250, 240));
        votePanel.setPreferredSize(new Dimension(200, 0));

        JLabel label = new JLabel("Вы угадали?");
        label.setFont(new Font("Arial", Font.BOLD, 16));

        yesButton = new JButton("ДА (+1 балл)");
        yesButton.setFont(new Font("Arial", Font.BOLD, 14));
        yesButton.setBackground(new Color(144, 238, 144));
        yesButton.setFocusPainted(false);
        yesButton.setPreferredSize(new Dimension(150, 50));

        noButton = new JButton(" НЕТ");
        noButton.setFont(new Font("Arial", Font.BOLD, 14));
        noButton.setBackground(new Color(227, 72, 72));
        noButton.setFocusPainted(false);
        noButton.setPreferredSize(new Dimension(150, 50));


        yesButton.addActionListener(e -> {
            gameClient.sendVote(true);
            votePanel.setVisible(false);
            addChatMessage("Вы", "Проголосовал(а): ДА");
        });

        noButton.addActionListener(e -> {
            gameClient.sendVote(false);
            votePanel.setVisible(false);
            addChatMessage("Вы", "Проголосовал(а): НЕТ");
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 2;
        votePanel.add(label, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        votePanel.add(yesButton, gbc);

        gbc.gridx = 1;
        votePanel.add(noButton, gbc);


        add(votePanel, BorderLayout.WEST);
        votePanel.setVisible(false);
    }


    private void connectToServer() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return gameClient.connect();
            }

            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (!connected) {
                        JOptionPane.showMessageDialog(GameGUI.this,
                                "Не удалось подключиться к серверу.\n" +
                                        "Убедитесь, что сервер запущен на localhost:12345",
                                "Ошибка подключения",
                                JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void sendChatMessage() {
        String message = chatInput.getText().trim();
        if (!message.isEmpty()) {
            gameClient.sendChatMessage(message);
            chatInput.setText("");
        }
    }


    public void addChatMessage(String sender, String message) {
        String time = String.format("%tH:%tM:%tS",
                new java.util.Date(), new java.util.Date(), new java.util.Date());

        String formattedMessage = String.format("[%s] %s: %s\n", time, sender, message);

        chatArea.append(formattedMessage);

        // кпутится само вниз
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public void updateQuestion(String questionText) {
        String htmlQuestion = "<html><div style='text-align: center; padding: 20px;'>"
                + "<h3 style='color: #;'> </h3>"
                + "<p style='font-size: 16px; color: #333;'>"
                + questionText
                + "</p></div></html>";
        questionLabel.setText(htmlQuestion);
        timerPanel.setTime(60);
        timerPanel.repaint();
    }

    public void updateTimer(int seconds) {
        timerPanel.setTime(seconds);
        timerPanel.repaint();
    }

    public void showAnswer(String answer) {
        String htmlAnswer = "<html><div style='text-align: center; padding: 20px;'>"
                + "<h3 style='color: #228B22;'>ПРАВИЛЬНЫЙ ОТВЕТ</h3>"
                + "<p style='font-size: 18px; color: #006400; font-weight: bold;'>"
                + answer
                + "</p></div></html>";
        questionLabel.setText(htmlAnswer);
    }

    public void showVotePanel() {
        votePanel.setVisible(true);
        yesButton.setEnabled(true);
        noButton.setEnabled(true);
    }

    public void hideVotePanel() {
        votePanel.setVisible(false);
    }

    public void updatePlayerList(String playersData) {
        playerListModel.clear();

        if (playersData == null || playersData.isEmpty()) {
            return;
        }

        String[] players = playersData.split(",");
        for (String player : players) {
            if (!player.isEmpty()) {
                String[] parts = player.split(":");
                if (parts.length >= 2) {
                    String name = parts[0];
                    String score = parts[1];
                    String displayText;
                    if (name.equals(playerName)) {
                        displayText = "Вы: " + name + ": " + score + " очков ";
                    } else {
                        displayText = "~ " + name + ": " + score + " очков";
                    }

                    playerListModel.addElement(displayText);

                    if (name.equals(playerName)) {
                        scoreLabel.setText(playerName + ": " + score + " очков");
                    }
                }
            }
        }
    }


    public void setStatus(String status) {
        statusLabel.setText("Статус: " + status);
    }

    @Override
    public void dispose() {
        gameClient.disconnect();
        timerPanel.stopAnimation();
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String playerName = JOptionPane.showInputDialog(
                    null,
                    "Введите ваше имя для игры в ЧГК:",
                    "Регистрация",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (playerName != null && !playerName.trim().isEmpty()) {
                new GameGUI(playerName.trim());
            }
        });
    }
}