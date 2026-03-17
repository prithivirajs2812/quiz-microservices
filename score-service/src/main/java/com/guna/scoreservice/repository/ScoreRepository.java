package com.guna.scoreservice.repository;

import com.guna.scoreservice.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    // 🏆 Leaderboard — sorted by score descending, then by time ascending
    List<Score> findAllByOrderByScoreDescAttemptedAtAsc();

    // 📋 History for a specific user
    List<Score> findByEmailOrderByAttemptedAtDesc(String email);
}
