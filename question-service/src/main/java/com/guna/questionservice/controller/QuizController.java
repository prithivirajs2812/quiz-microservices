package com.guna.questionservice.controller;

import com.guna.questionservice.entity.Question;
import com.guna.questionservice.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/api/quiz")

public class QuizController {

    private final QuestionRepository questionRepository;
    private final WebClient scoreServiceClient;

    public QuizController(QuestionRepository questionRepository, WebClient scoreServiceClient) {
        this.questionRepository = questionRepository;
        this.scoreServiceClient = scoreServiceClient;
    }

    // 📝 Submit quiz answers, calculate score, and persist via Score Service
    @PostMapping("/submit")
    public Map<String, Object> submitQuiz(
            @RequestParam String username,
            @RequestParam String email,
            @RequestBody Map<Long, String> answers) {

        int score = 0;
        int total = answers.size();

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long qid = entry.getKey();
            String userAnswer = entry.getValue();
            Question question = questionRepository.findById(qid).orElse(null);

            if (question != null && question.getCorrectAnswer().equals(userAnswer)) {
                score++;
            }
        }

        final int finalScore = score;
        final int finalTotal = total;

        // Call the score-service to save the result
        Map<String, Object> result = scoreServiceClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/scores/submit")
                        .queryParam("username", username)
                        .queryParam("email", email)
                        .queryParam("scored", finalScore)
                        .queryParam("total", finalTotal)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .block(); // Blocking call to get the response

        return result;
    }
}
