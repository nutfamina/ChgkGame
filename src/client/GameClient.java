package client;

import common.Protocol;
import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class GameClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameGUI gui;
    private String playerName;
    private boolean connected;
    private ExecutorService networkThread;

    public GameClient(String playerName, GameGUI gui) {
        this.playerName = playerName;
        this.gui = gui;
        this.connected = false;
        this.networkThread = Executors.newSingleThreadExecutor();
    }

    public boolean connect() {
        try {
            socket = new Socket("localhost", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;

            out.println(Protocol.createJoin(playerName));

            networkThread.execute(() -> receiveMessages());

            SwingUtilities.invokeLater(() -> {
                gui.addChatMessage("Система", "Подключено к серверу как " + playerName);
            });
            return true;

        } catch (ConnectException e) {
            System.err.println("Сервер выключен: " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
            return false;
        }
    }

    private void receiveMessages() {
        try {
            String message;
            while (connected && (message = in.readLine()) != null) {
                System.out.println("СЕРВЕР " + message);
                processServerMessage(message);
            }
        } catch (SocketException e) {

        } catch (IOException e) {
            if (connected) {
                SwingUtilities.invokeLater(() -> {
                    gui.addChatMessage("Система", "Потеряно соединение с сервером");
                });
            }
        }
    }

    //слушаем от сервера и отображаем в гуи от ХЭНДЛЕРА ЧЕРЕЗ СОКЕЕЕТ
    private void processServerMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            try {
                String[] parts = Protocol.parse(message);
                if (parts.length == 0) return;
                //если сообщение вообще не пустое после того как парсим, то в зависимости от типа сообщения
                String type = parts[0];

                switch (type) {
                    case Protocol.CHAT:
                        if (parts.length >= 3) {
                            gui.addChatMessage(parts[1], parts[2]);
                        }
                        break;

                    case Protocol.QUESTION:
                        if (parts.length >= 3) {
                            gui.updateQuestion(parts[2]);
                        }
                        break;

                    case Protocol.TIMER:
                        if (parts.length >= 2) {
                            try {
                                int seconds = Integer.parseInt(parts[1]);
                                gui.updateTimer(seconds);
                            } catch (NumberFormatException e) {

                            }
                        }
                        break;

                    case Protocol.SHOW_ANSWER:
                        if (parts.length >= 2) {
                            gui.showAnswer(parts[1]);
                            gui.addChatMessage("Сервер", "Правильный ответ: " + parts[1]);
                        }
                        break;

                    case Protocol.VOTE_REQUEST:
                        gui.showVotePanel();
                        gui.addChatMessage("Сервер", "Голосование: взяли ли вы вопрос ?");
                        break;

                    case Protocol.PLAYERS:
                        if (parts.length >= 2) {
                            gui.updatePlayerList(parts[1]);
                        }
                        break;

                    case Protocol.ERROR:
                        if (parts.length >= 2) {
                            JOptionPane.showMessageDialog(gui,
                                    parts[1], "Ошибка", JOptionPane.ERROR_MESSAGE);
                        }
                        break;

                    case Protocol.NEXT:
                        gui.addChatMessage("Сервер", "Следующий вопрос через 5 секунд...");
                        gui.hideVotePanel();
                        break;

                    case Protocol.START:
                        gui.setStatus("Игра идет");
                        break;

                    default:
                        System.out.println("Неизвестный тип сообщения: " + message);
                }
            } catch (Exception e) {
                System.err.println("Ошибка обработки сообщения: " + e.getMessage());
            }
        });
    }

    public void sendChatMessage(String message) {
        if (connected && out != null) {
            out.println(Protocol.createChat(playerName, message));
        }
    }

    public void sendVote(boolean isCorrect) {
        if (connected && out != null) {
            out.println(Protocol.createVote(playerName, isCorrect));
        }
    }

    public void sendStartGame() {
        if (connected && out != null) {
            out.println("start");
        }
    }

    public void disconnect() {
        connected = false;
        networkThread.shutdownNow();

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
        }
    }

}