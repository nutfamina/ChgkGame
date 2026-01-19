package utils;

import common.Question;
import java.io.*;
import java.util.*;

public class QuestionLoader {

    public static List<Question> loadQuestions() {
        List<Question> questions = tryLoadFromFile();
        
        if (questions.isEmpty()) {
            System.out.println("Файл с вопросами не найден, использую встроенные вопросы");
            return getBuiltInQuestions();
        }
        
        System.out.println("Загружено " + questions.size() + " вопросов из файла");
        return questions;
    }
    

    private static List<Question> tryLoadFromFile() {
        List<Question> questions = new ArrayList<>();
        File file = new File("data/questions.txt");
        
        if (!file.exists()) {
            return questions;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int id = 1;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String category = parts[0].trim();
                    String text = parts[1].trim();
                    String answer = parts[2].trim();
                    
                    Question question = new Question(id++, category, text, answer, 1);
                    questions.add(question);
                }
            }
            
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла вопросов: " + e.getMessage());
        }
        
        return questions;
    }

    private static List<Question> getBuiltInQuestions() {
        List<Question> questions = new ArrayList<>();

        questions.add(new Question(1, "История", 
            "С 3 по 9 мая 1995 года из Нижнего Новгорода в Москву и обратно прошел автопробег, посвященный победе в Великой Отечественной войне, в котором приняли участие автомобили только одной марки. Назовите марку машин.\n" +
                    "Время!?", "Только Победы", 1));
        questions.add(new Question(2, "Наука", 
            "Анализируя преимущества разных языков, один интернет-пользователь замечает, что у ИКСА их, по крайней мере, два. Догадавшись, что мы имеем в виду под преимуществами, назовите ИКС.", "С++", 1));
        questions.add(new Question(3, "География", 
            "С точки зрения создателя рекламного ролика на английском телевидение Они прилетают к нам со всех сторон света. Также, они  — это ответ на пять вопросов: кто, что, когда, где и почему\n" +
                    "Назовите их на английском языке.", "News", 1));
        questions.add(new Question(4, "Литература", 
            "В книге Олега Пелипейченко Сказки для взрослых Бегемот представлен лектором по высшей математике с усыпляющим голосом. Мы не просим ответить, какое прилагательное мы заменили в тексте этого вопроса. Назовите слово, которое мы заменили словом Бегемот. ", "Кот Баюн", 2));
        questions.add(new Question(5, "Музыка", 
            "Астероид номер 1900 был назван не в честь артиллеристки или ракетчицы, а в честь лётчицы Зеленко – единственной женщины, совершившей воздушный таран. Напишите уменьшительную форму имени этой лётчицы.", "Катюша", 1));

        return questions;
    }
}