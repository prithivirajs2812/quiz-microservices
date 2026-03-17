package com.guna.scoreservice.controller;

import com.guna.scoreservice.entity.Score;
import com.guna.scoreservice.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scores")

public class ScoreController {

    @Autowired
    private ScoreRepository scoreRepository;

    // 📝 Submit quiz, calculate score and save — called with pre-computed answers
    @PostMapping("/submit")
    public Map<String, Object> submitAndSave(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam int scored,
            @RequestParam int total) {

        Score score = new Score();
        score.setUsername(username);
        score.setEmail(email);
        score.setScore(scored);
        score.setTotal(total);
        score.setAttemptedAt(LocalDateTime.now());
        scoreRepository.save(score);

        return Map.of(
                "message", "You scored " + scored + " out of " + total,
                "score", scored,
                "total", total
        );
    }

    // 🏆 Leaderboard — best scores first
    @GetMapping("/leaderboard")
    public List<Score> getLeaderboard() {
        return scoreRepository.findAllByOrderByScoreDescAttemptedAtAsc();
    }

    // 📋 Score history for a specific user
    @GetMapping("/history")
    public List<Score> getUserHistory(@RequestParam String email) {
        return scoreRepository.findByEmailOrderByAttemptedAtDesc(email);
    }

    // 🧹 Internal endpoint — called by question-service when questions change
    @DeleteMapping("/clear")
    public String clearScores() {
        scoreRepository.deleteAll();
        return "All scores cleared";
    }
}
