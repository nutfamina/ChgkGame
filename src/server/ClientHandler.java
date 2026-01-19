package server;

import common.Protocol;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private GameServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String playerName;
    private boolean connected;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
        this.connected = true;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String message = in.readLine();
            if (message == null) {
                disconnect();
                return;
            }

            String[] parts = Protocol.parse(message);
            if (parts.length >= 2 && Protocol.JOIN.equals(parts[0])) {
                String requestedName = parts[1];

                if (!server.registerPlayer(requestedName, this)) {
                    sendMessage(Protocol.ERROR + "|Имя '" + requestedName + "' уже занято или игра уже началась");
                    disconnect();
                    return;
                }


                sendMessage(Protocol.CHAT + "|Сервер|Добро пожаловать, " + requestedName + "!");

                while (connected && (message = in.readLine()) != null) {
                    processMessage(message);
                }
            } else {
                sendMessage(Protocol.ERROR + "|Первое сообщение должно быть JOIN|ваше_имя");
                disconnect();
            }

        } catch (IOException e) {
            System.err.println("Ошибка в обработчике клиента: " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    private void processMessage(String message) {

        //получает сообщение от гэйм клиента от гуи и передает серверу

        String[] parts = Protocol.parse(message);
        if (parts.length == 0) return;

        String command = parts[0];

        switch (command) {
            case Protocol.CHAT:
                if (parts.length >= 3) {
                    String msg = parts[2];
                    server.broadcast(Protocol.createChat(playerName, msg));
                }
                break;

            case Protocol.VOTE:
                if (parts.length >= 3) {
                    boolean isCorrect = "yes".equals(parts[2]);
                    server.processVote(playerName, isCorrect);
                }
                break;

            case "start":
                if (playerName != null) {
                    server.startGame();
                }
                break;

            default:
                System.out.println("Неизвестная команда от " + playerName + ": " + command);
        }
    }


    //отправляем своему клиенту через сокет сообщения
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void disconnect() {
        connected = false;

        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при отключении клиента: " + e.getMessage());
        }

        server.removePlayer(playerName);
        System.out.println("Клиент отключен: " + (playerName != null ? playerName : "неизвестный"));
    }


    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
}