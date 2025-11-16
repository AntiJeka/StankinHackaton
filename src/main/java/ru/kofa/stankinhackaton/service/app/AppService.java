package ru.kofa.stankinhackaton.service.app;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.exception.CardNotFoundException;
import ru.kofa.stankinhackaton.exception.IconNotFoundException;
import ru.kofa.stankinhackaton.exception.ReviewNotFoundException;
import ru.kofa.stankinhackaton.model.*;
import ru.kofa.stankinhackaton.repository.*;
import ru.kofa.stankinhackaton.request.CardRequest;
import ru.kofa.stankinhackaton.request.ReviewRequest;

import javax.sql.rowset.serial.SerialBlob;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@Service
@AllArgsConstructor
public class AppService implements IAppService {
    private final CardRepository cardRepository;
    private final MenuIconRepository menuIconRepository;
    private final IconMenuRepository iconMenuRepository;
    private final IconCardRepository iconCardRepository;
    private final ScreenshotRepository screenshotRepository;
    private final ReviewRepository reviewRepository;

    // <== CARD ==>

    @Override
    public CardApp getCardAppById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
    }

    @Override
    public CardApp createApp(CardRequest request) {
        CardApp cardApp = new CardApp();
        cardApp.setName(request.getName());
        cardApp.setCreator(request.getCreator());
        cardApp.setCategories(request.getCategories());
        cardApp.setAgeRating(request.getAgeRating());
        cardApp.setDescription(request.getDescription());

        CardApp savedCardApp = cardRepository.save(cardApp);

        MenuIcon menuIcon = new MenuIcon();
        menuIcon.setName(request.getName());
        menuIcon.setCategories(request.getCategories());
        menuIcon.setCard(savedCardApp);

        menuIconRepository.save(menuIcon);

        return savedCardApp;
    }

    @Override
    @Transactional
    public void deleteCard(Long id) {
        CardApp cardApp = getCardAppById(id);

        cardRepository.delete(cardApp);
    }

    // <== SCREENSHOOT ==>

    @Override
    public CardApp addScreenshot(List<MultipartFile> files, Long id) {
        CardApp card = getCardAppById(id);

        for (MultipartFile file : files) {
            try {
                ScreenShotImage screen = new ScreenShotImage();
                screen.setFileName(file.getOriginalFilename());
                screen.setFileType(file.getContentType());
                screen.setImage(new SerialBlob(file.getBytes()));
                screen.setCard(card);

                screenshotRepository.save(screen);

            } catch (IOException | SQLException e) {
                throw new RuntimeException(e.getMessage());
            }
        }
        return card;
    }

    @Override
    public CardApp updateScreenshoot(MultipartFile file, Long id) {
        ScreenShotImage screen = getScreenshootById(id);
        try {
            screen.setFileName(file.getOriginalFilename());
            screen.setFileType(file.getContentType());
            screen.setImage(new SerialBlob(file.getBytes()));

            screenshotRepository.save(screen);

        } catch (IOException | SQLException e) {
            throw new RuntimeException(e.getMessage());
        }

        return screen.getCard();
    }

    @Override
    public CardApp deleteScreenshoot(Long id) {
        ScreenShotImage screen = screenshotRepository.findById(id).orElse(null);
        if (screen != null) {
            CardApp cardApp = screen.getCard();

            screenshotRepository.delete(screen);
            return cardApp;
        }
        return null;
    }

    // <== CARD ICON ==>

    @Override
    public CardApp updateCardAppIcon(MultipartFile file, Long id) {
        CardApp card = getCardAppById(id);

        try {
            IconCard iconCard = card.getImageIcon();
            iconCard.setFileName(file.getOriginalFilename());
            iconCard.setFileType(file.getContentType());
            iconCard.setImage(new SerialBlob(file.getBytes()));

            iconCardRepository.save(iconCard);

        } catch (IOException | SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return card;
    }

    @Override
    public CardApp deleteIconCard(Long id) {
        CardApp cardApp = getCardAppById(id);

        if (cardApp.getImageIcon() != null) {
            IconCard iconCard = cardApp.getImageIcon();
            cardApp.setImageIcon(null); // Разрываем связь
            iconCardRepository.delete(iconCard);
            cardRepository.save(cardApp);
        }

        return cardApp;
    }

    @Override
    public CardApp addCardIcon(MultipartFile file, Long cardId) {
        CardApp card = getCardAppById(cardId);

        try {
            IconCard iconCard = iconCardRepository.findByCardId(cardId)
                    .orElse(new IconCard());

            iconCard.setFileName(file.getOriginalFilename());
            iconCard.setFileType(file.getContentType());
            iconCard.setImage(new SerialBlob(file.getBytes()));
            iconCard.setCard(card);

            iconCardRepository.save(iconCard);

        } catch (IOException | SQLException e) {
            throw new RuntimeException("Error processing icon file: " + e.getMessage());
        }

        return getCardAppById(cardId);
    }

    @Override
    public IconCard getIconCard(Long iconId) {
        return iconCardRepository.findById(iconId)
                .orElseThrow(() -> new IconNotFoundException("Icon not found"));
    }

    // <== REVIEWS ==>

    @Override
    public Review addReviews(ReviewRequest request, Long cardId) {
        CardApp card = getCardAppById(cardId);

        Review review = new Review();
        review.setUsername(request.getUsername());
        review.setGrade(request.getGrade());
        review.setComment(request.getComment());
        review.setCard(card);

        reviewRepository.save(review);

        CardApp cardApp = getCardAppById(cardId);
        MenuIcon menuIcon = cardApp.getMenu();

        double grade = calculateGrade(cardApp);

        cardApp.setGrade(grade);
        menuIcon.setGrade(grade);

        cardRepository.save(cardApp);
        menuIconRepository.save(menuIcon);

        return review;
    }

    @Override
    public Review getReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ReviewNotFoundException("Not found"));
    }

    @Override
    public List<Review> getReviews(Long cardId) {
        return getCardAppById(cardId).getReviews();
    }

    @Override
    public Review updateReviews(ReviewRequest request, Long reviewId) {
        Review review = getReview(reviewId);

        review.setComment(request.getComment());
        review.setGrade(request.getGrade());

        Review saveReview = reviewRepository.save(review);

        CardApp cardApp = saveReview.getCard();
        MenuIcon menuIcon = cardApp.getMenu();

        double grade = calculateGrade(cardApp);

        cardApp.setGrade(grade);
        menuIcon.setGrade(grade);

        cardRepository.save(cardApp);
        menuIconRepository.save(menuIcon);

        return saveReview;
    }

    @Override
    public void deleteReview(Long reviewId) {
        Review review = getReview(reviewId);

        reviewRepository.delete(review);
    }

    // <== SIDE METHODS ==>

    private ScreenShotImage getScreenshootById(Long id) {
        return screenshotRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Screenshot not found"));
    }

    private double calculateGrade(CardApp cardApp) {
        List<Review> reviews = cardApp.getReviews();

        int count = reviews.size();
        if (count != 0) {
            double sum = 0.0;
            for (Review review : reviews) {
                sum += review.getGrade();
            }

            return sum / count;
        }

        return 0.0;
    }
}
