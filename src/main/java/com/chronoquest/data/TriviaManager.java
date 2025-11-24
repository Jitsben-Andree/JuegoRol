package com.chronoquest.data;

import com.chronoquest.core.GamePanel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class TriviaManager {

    private GamePanel gp;
    private List<Question> questions;
    private List<Question> askedQuestions;

    // Clase interna para el modelo de datos de las preguntas
    public static class Question {
        public String question;
        public String[] options;
        public int correctIndex;
    }

    public TriviaManager(GamePanel gp) {
        this.gp = gp;
        this.questions = new ArrayList<>();
        this.askedQuestions = new ArrayList<>();
    }

    public void loadQuestions(String epoch) {
        String filePath = "";
        switch (epoch) {
            case "greece":
                filePath = "/data/questions_greece.json";
                break;
            case "industrial":
                filePath = "/data/questions_industrial.json";
                break;
            case "future":
                filePath = "/data/questions_future.json";
                break;
            default:
                System.out.println("Época no reconocida: " + epoch);
                return;
        }

        try (InputStream is = getClass().getResourceAsStream(filePath)) {
            if (is == null) {
                System.out.println("No se pudo encontrar el archivo de preguntas: " + filePath);
                return;
            }
            InputStreamReader reader = new InputStreamReader(is);
            Gson gson = new Gson();
            Type questionListType = new TypeToken<ArrayList<Question>>(){}.getType();
            questions = gson.fromJson(reader, questionListType);
            Collections.shuffle(questions); // Barajar las preguntas
            askedQuestions.clear();
        } catch (Exception e) {
            System.out.println("Error al cargar las preguntas desde " + filePath);
            e.printStackTrace();
        }
    }

    public Question getQuestion() {
        if (questions.isEmpty()) {
            // Si todas las preguntas han sido hechas, se barajan de nuevo
            questions.addAll(askedQuestions);
            askedQuestions.clear();
            Collections.shuffle(questions);
        }
        
        if (!questions.isEmpty()) {
            Question q = questions.remove(0);
            askedQuestions.add(q);
            return q;
        }
        
        return null; // No hay preguntas disponibles
    }
}
