package server;

import common.Protocol;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class GameServer {
    private static final int PORT = 12345;
    private static final int MAX_PLAYERS = 6;

    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private List<ClientHandler> clients;
    private Map<String, Integer> playerScores;
    private List<String> connectedPlayers;
    private boolean gameStarted = false;


    private List<String[]> questions;
    private int currentQuestionIndex = 0;
    private String currentCorrectAnswer = "";

    public GameServer() {
        this.clients = new ArrayList<>();
        this.playerScores = new ConcurrentHashMap<>();
        this.connectedPlayers = new ArrayList<>();
        this.threadPool = Executors.newFixedThreadPool(MAX_PLAYERS);
        this.questions = new ArrayList<>();

        loadQuestions();

    }

    private void loadQuestions() {
        questions.clear();
        List<common.Question> loadedQuestions = utils.QuestionLoader.loadQuestions();

        for (common.Question q : loadedQuestions) {
            questions.add(new String[]{
                    String.valueOf(q.getId()),
                    q.getCategory(),
                    q.getText(),
                    q.getAnswer(),
                    String.valueOf(q.getDifficulty())
            });
        }
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println(" СЕРВЕР ЧГК ЗАПУЩЕН");
            System.out.println("Порт: " + PORT);
            System.out.println("Макс. игроков: " + MAX_PLAYERS);
            System.out.println("Ожидание подключений...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();

                if (connectedPlayers.size() >= MAX_PLAYERS) {
                    System.out.println("Достигнут лимит игроков (" + MAX_PLAYERS + ")");
                    PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                    out.println(Protocol.ERROR + "|Сервер переполнен. Максимум " + MAX_PLAYERS + " игроков");
                    clientSocket.close();
                    continue;
                }

                System.out.println("Новое подключение: " + clientSocket.getInetAddress());

                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                threadPool.execute(clientHandler);
            }

        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        } finally {
            shutdown();
        }
    }


    public synchronized boolean registerPlayer(String playerName, ClientHandler handler) {
        if (connectedPlayers.contains(playerName)) {
            System.out.println("Игрок '" + playerName + "' уже существует.");
            return false;
        }

        if (gameStarted) {
            System.out.println("Игра уже началась. '" + playerName + "' не может присоединиться.");
            return false;
        }

        connectedPlayers.add(playerName);
        playerScores.put(playerName, 0);
        handler.setPlayerName(playerName);

        System.out.println("Игрок зарегистрирован: " + playerName);
        System.out.println("Всего игроков: " + connectedPlayers.size());

        broadcastPlayerList();
        broadcast(Protocol.CHAT + "|Сервер|Игрок " + playerName + " присоединился к игре!");

        return true;
    }

    public synchronized void removePlayer(String playerName) {
        if (playerName != null) {
            connectedPlayers.remove(playerName);
            playerScores.remove(playerName);
            System.out.println("Игрок отключен: " + playerName);
            System.out.println("Осталось игроков: " + connectedPlayers.size());

            broadcastPlayerList();
            broadcast(Protocol.CHAT + "|Сервер|Игрок " + playerName + " покинул игру");
        }
    }

    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            if (client.isConnected()) {
                client.sendMessage(message);
            }
        }
    }

    private void broadcastPlayerList() {
        StringBuilder sb = new StringBuilder();
        sb.append(Protocol.PLAYERS).append("|");

        for (int i = 0; i < connectedPlayers.size(); i++) {
            if (i > 0) sb.append(",");
            String player = connectedPlayers.get(i);
            sb.append(player).append(":").append(playerScores.get(player));
        }
        broadcast(sb.toString());
    }


    public synchronized void startGame() {
        if (connectedPlayers.size() < 1) {
            broadcast(Protocol.CHAT + "|Сервер|Недостаточно игроков для начала игры!");
            return;
        }
        gameStarted = true;
        currentQuestionIndex = 0;

        System.out.println("\nИГРА НАЧАЛАСЬ");
        System.out.println("Игроков: " + connectedPlayers.size());

        broadcast(Protocol.CHAT + "|Сервер|Игра начинается! Удачи!");
        broadcast(Protocol.START);

        sendNextQuestion();
    }

    private void sendNextQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            endGame();
            return;
        }

        String[] questionData = questions.get(currentQuestionIndex);
        currentCorrectAnswer = questionData[3];

        String questionMsg = Protocol.createQuestion(
                Integer.parseInt(questionData[0]),
                questionData[2]
        );

        System.out.println("\n--- ВОПРОС " + questionData[0] + " ---");
        System.out.println("Категория: " + questionData[1]);
        System.out.println("Вопрос: " + questionData[2]);
        System.out.println("Ответ: " + questionData[3]);

        broadcast(Protocol.CHAT + "|Сервер|Категория: " + questionData[1]);
        broadcast(questionMsg); //номер текст рассылаем вопросав
        startQuestionTimer();
    }

    private void startQuestionTimer() {
        new Thread(() -> {
            try {

                for (int i = 60; i > 0; i--) {
                    Thread.sleep(1000);
                    broadcast(Protocol.TIMER + "|" + i);

                    if (i == 30 || i == 10 || i <= 5) {
                        broadcast(Protocol.CHAT + "|Сервер|Осталось " + i + " секунд...");
                    }
                }


                broadcast(Protocol.SHOW_ANSWER + "|" + currentCorrectAnswer);
                broadcast(Protocol.CHAT + "|Сервер|Правильный ответ: " + currentCorrectAnswer);

                broadcast(Protocol.VOTE_REQUEST);
                broadcast(Protocol.CHAT + "|Сервер|Вы взяли вопрос?");

                Thread.sleep(10000);
                currentQuestionIndex++;
                broadcast(Protocol.NEXT);
                broadcast(Protocol.CHAT + "|Сервер|Следующий вопрос через 5 секунд...");

                Thread.sleep(5000);
                sendNextQuestion();

            } catch (InterruptedException e) {
                System.err.println("Таймер прерван: " + e.getMessage());
            }
        }).start();
    }

    public synchronized void processVote(String playerName, boolean isCorrect) {
        if (isCorrect) {
            int currentScore = playerScores.getOrDefault(playerName, 0);
            playerScores.put(playerName, currentScore + 1);
            System.out.println(playerName + " угадал! Новый счет: " + (currentScore + 1));

            broadcast(Protocol.CHAT + "|Сервер|" + playerName + " взял вопрос! +1 балл");
            broadcastPlayerList();
        } else {
            System.out.println(playerName + " не угадал");
            broadcast(Protocol.CHAT + "|Сервер|" + playerName + " не взял вопрос");
        }
    }

    private void endGame() {
        System.out.println("\n=== ИГРА ОКОНЧЕНА ===");
        String winner = "";
        int maxScore = -1;

        for (Map.Entry<String, Integer> entry : playerScores.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                winner = entry.getKey();
            }
            System.out.println(entry.getKey() + ": " + entry.getValue() + " очков");
        }

        broadcast(Protocol.CHAT + "|Сервер|=== ИГРА ОКОНЧЕНА ===");
        broadcast(Protocol.CHAT + "|Сервер|Победитель: " + winner + " с " + maxScore + " очками!");
        broadcast(Protocol.CHAT + "|Сервер|Спасибо за игру!");

        gameStarted = false;
        currentQuestionIndex = 0;

        for (String player : playerScores.keySet()) {
            playerScores.put(player, 0);
        }
        broadcastPlayerList();
    }

    private void shutdown() {
        System.out.println("\nЗавершение работы сервера...");

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            threadPool.shutdown();
            if (!threadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }

            for (ClientHandler client : clients) {
                client.disconnect();
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("Ошибка при завершении: " + e.getMessage());
        }

        System.out.println("Сервер остановлен.");
    }

    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.start();
    }
}