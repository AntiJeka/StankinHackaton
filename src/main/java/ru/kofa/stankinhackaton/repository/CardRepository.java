package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.CardApp;

@Repository
public interface CardRepository extends JpaRepository<CardApp, Long> {
}
