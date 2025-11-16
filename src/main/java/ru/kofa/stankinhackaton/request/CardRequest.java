package ru.kofa.stankinhackaton.request;

import lombok.Data;

import java.util.List;

@Data
public class CardRequest {
    private String name;
    private List<String> categories;
    private int ageRating;
    private String description;
    private String creator;
}
