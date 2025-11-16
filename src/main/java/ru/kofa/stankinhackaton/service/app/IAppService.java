package ru.kofa.stankinhackaton.service.app;

import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.IconCard;
import ru.kofa.stankinhackaton.model.Review;
import ru.kofa.stankinhackaton.request.CardRequest;
import ru.kofa.stankinhackaton.request.ReviewRequest;

import java.util.List;

public interface IAppService {
    CardApp getCardAppById(Long id);
    CardApp createApp(CardRequest request);
    void deleteCard(Long id);

    CardApp addScreenshot(List<MultipartFile> files, Long id);
    CardApp updateScreenshoot(MultipartFile file, Long id);
    CardApp deleteScreenshoot(Long id);

    CardApp deleteIconCard(Long id);
    CardApp updateCardAppIcon(MultipartFile file, Long id);
    CardApp addCardIcon(MultipartFile file, Long cardId);
    IconCard getIconCard(Long iconId);

    Review addReviews(ReviewRequest request, Long cardId);
    Review getReview(Long id);
    List<Review> getReviews(Long id);
    Review updateReviews(ReviewRequest request,Long reviewId);
    void deleteReview(Long reviewId);
}
