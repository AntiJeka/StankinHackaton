package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.IconCard;

import java.util.Optional;

@Repository
public interface IconCardRepository extends JpaRepository<IconCard, Long> {
    Optional<IconCard> findByCardId(Long cardId);
}
