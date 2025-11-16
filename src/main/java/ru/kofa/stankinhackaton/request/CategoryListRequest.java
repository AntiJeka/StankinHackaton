package ru.kofa.stankinhackaton.request;

import lombok.Data;

import java.util.List;

@Data
public class CategoryListRequest {
    private List<String> categories;
}
