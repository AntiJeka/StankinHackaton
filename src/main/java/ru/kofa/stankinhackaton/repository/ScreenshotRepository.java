package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.ScreenShotImage;

@Repository
public interface ScreenshotRepository extends JpaRepository<ScreenShotImage, Long> {
    void deleteAllByCard(CardApp card);
}
