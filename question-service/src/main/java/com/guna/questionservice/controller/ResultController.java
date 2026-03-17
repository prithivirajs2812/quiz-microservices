package com.guna.questionservice.controller;

import com.guna.questionservice.entity.Question;
import com.guna.questionservice.entity.UserAnswer;
import com.guna.questionservice.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/result")

public class ResultController {

    @Autowired
    private QuestionRepository questionRepository;

    // 📝 Submit quiz as a list of UserAnswer objects — returns score string
    @PostMapping("/submit")
    public String submitQuiz(@RequestBody List<UserAnswer> answers) {

        int score = 0;

        for (UserAnswer ua : answers) {

            Question question = questionRepository
                    .findById(ua.getQuestionId())
                    .orElse(null);

            if (question != null &&
                    question.getCorrectAnswer().equalsIgnoreCase(ua.getSelectedOption())) {
                score++;
            }
        }

        return "Your Score: " + score;
    }
}
