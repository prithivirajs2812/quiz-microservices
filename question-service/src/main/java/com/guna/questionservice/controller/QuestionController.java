package com.guna.questionservice.controller;

import com.guna.questionservice.entity.Question;
import com.guna.questionservice.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@RestController
@RequestMapping("/api/questions")

public class QuestionController {

    private final QuestionRepository questionRepository;
    private final WebClient scoreServiceClient;

    @Autowired
    public QuestionController(QuestionRepository questionRepository, WebClient scoreServiceClient) {
        this.questionRepository = questionRepository;
        this.scoreServiceClient = scoreServiceClient;
    }

    // ➕ Add new question — clears leaderboard via Score Service
    @PostMapping("/add")
    public Question addQuestion(@RequestBody Question question) {
        Question saved = questionRepository.save(question);
        clearScores(); // 🧹 Notify score-service to clear all scores
        return saved;
    }

    // 📋 Get all questions
    @GetMapping("/all")
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    // ✏️ Update question — clears leaderboard via Score Service
    @PutMapping("/update/{id}")
    public Question updateQuestion(@PathVariable Long id, @RequestBody Question updated) {
        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        existing.setQuestionTitle(updated.getQuestionTitle());
        existing.setOptionA(updated.getOptionA());
        existing.setOptionB(updated.getOptionB());
        existing.setOptionC(updated.getOptionC());
        existing.setOptionD(updated.getOptionD());
        existing.setCorrectAnswer(updated.getCorrectAnswer());

        Question saved = questionRepository.save(existing);
        clearScores(); // 🧹 Notify score-service to clear all scores
        return saved;
    }

    // 🗑️ Delete question — clears leaderboard via Score Service
    @DeleteMapping("/delete/{id}")
    public String deleteQuestion(@PathVariable Long id) {
        questionRepository.deleteById(id);
        clearScores(); // 🧹 Notify score-service to clear all scores
        return "Question deleted successfully";
    }

    /**
     * Calls the score-service to delete all scores.
     * Fire-and-forget (non-blocking).
     */
    private void clearScores() {
        scoreServiceClient.delete()
                .uri("/api/scores/clear")
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                        result -> System.out.println("✅ Scores cleared: " + result),
                        error  -> System.err.println("⚠️ Could not clear scores: " + error.getMessage())
                );
    }
}
