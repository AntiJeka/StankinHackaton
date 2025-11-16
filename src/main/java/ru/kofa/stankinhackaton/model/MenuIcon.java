package ru.kofa.stankinhackaton.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MenuIcon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double grade;

    @OneToOne(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    private IconMenu icon;

    @OneToOne
    @JoinColumn(name = "card_id")
    private CardApp card;

    @ElementCollection
    @CollectionTable(name = "menu_categories", joinColumns = @JoinColumn(name = "menu_id"))
    @Column(name = "category")
    private List<String> categories;
}
