package com.guna.questionservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class UserAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long questionId;
    private String selectedOption;
}
