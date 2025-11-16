package ru.kofa.stankinhackaton.request;

import lombok.Data;

@Data
public class ReviewRequest {
    private String username;
    private double grade;
    private String comment;
}
