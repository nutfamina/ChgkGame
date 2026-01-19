package common;

public class Protocol {

    public static final String JOIN = "JOIN";
    public static final String START = "START";
    public static final String QUESTION = "QUESTION";
    public static final String TIMER = "TIMER";
    public static final String SHOW_ANSWER = "SHOW_ANSWER";
    public static final String VOTE_REQUEST = "VOTE_REQUEST";
    public static final String VOTE = "VOTE";
    public static final String NEXT = "NEXT";
    public static final String CHAT = "CHAT";
    public static final String PLAYERS = "PLAYERS";
    public static final String ERROR = "ERROR";

    public static String createJoin(String name) {
        return JOIN + "|" + name;
    }
    
    public static String createQuestion(int id, String text) {
        return QUESTION + "|" + id + "|" + text;
    }
    
    public static String createChat(String name, String message) {
        return CHAT + "|" + name + "|" + message;
    }
    
    public static String createVote(String name, boolean correct) {
        return VOTE + "|" + name + "|" + (correct ? "yes" : "no");
    }

    public static String[] parse(String message) {
        return message.split("\\|");
    }
}