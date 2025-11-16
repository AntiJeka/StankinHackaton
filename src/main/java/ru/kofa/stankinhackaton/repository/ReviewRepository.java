package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    void deleteAllByCard(CardApp card);
}
