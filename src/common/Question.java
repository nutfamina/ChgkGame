package common;

public class Question {
    private int id;
    private String category;
    private String text;
    private String answer;
    private int difficulty;

    public Question(int id, String category, String text, String answer, int difficulty) {
        this.id = id;
        this.category = category;
        this.text = text;
        this.answer = answer;
        this.difficulty = difficulty;
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getText() { return text; }
    public String getAnswer() { return answer; }
    public int getDifficulty() { return difficulty; }
    
    @Override
    public String toString() {
        return "Вопрос " + id + " [" + category + "]: " + text;
    }
}