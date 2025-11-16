package ru.kofa.stankinhackaton.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.exception.CardNotFoundException;
import ru.kofa.stankinhackaton.exception.IconNotFoundException;
import ru.kofa.stankinhackaton.exception.ReviewNotFoundException;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.IconCard;
import ru.kofa.stankinhackaton.model.Review;
import ru.kofa.stankinhackaton.request.CardRequest;
import ru.kofa.stankinhackaton.request.ReviewRequest;
import ru.kofa.stankinhackaton.response.ApiResponse;
import ru.kofa.stankinhackaton.service.app.IAppService;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@AllArgsConstructor
public class CardAppController {
    private final IAppService appService;

    // <== CARD ==>

    @GetMapping("/card/{cardId}/card")
    public ResponseEntity<ApiResponse> getCardById(@PathVariable Long cardId) {
        try {
            CardApp card = appService.getCardAppById(cardId);
            return ResponseEntity.ok(new ApiResponse("Success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @PostMapping("/card/add")
    public ResponseEntity<ApiResponse> addCardApp(@RequestBody CardRequest request) {
        try {
            CardApp newCard = appService.createApp(request);
            return ResponseEntity.ok(new ApiResponse("Success", newCard));

        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @DeleteMapping("/card/{cardId}/delete/card")
    public ResponseEntity<ApiResponse> deleteCard(@PathVariable Long cardId) {
        try {
            CardApp card = appService.getCardAppById(cardId);
            if (card != null) {
                appService.deleteCard(cardId);
                return ResponseEntity.ok(new ApiResponse("Delete success", null));
            }
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("Delete failed", HttpStatus.INTERNAL_SERVER_ERROR));
    }

    // <== SCREENSHOOT ==>

    @PostMapping("/card/{cardId}/add/screenshot")
    public ResponseEntity<ApiResponse> addScreenshot(@RequestParam List<MultipartFile> files, @PathVariable Long cardId) {
        try {
            CardApp card = appService.addScreenshot(files, cardId);
            return ResponseEntity.ok(new ApiResponse("Success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @PutMapping("/card/update/{screenId}/screenshot")
    public ResponseEntity<ApiResponse> updateCardScreenShoot(@RequestParam MultipartFile file, @PathVariable Long screenId) {
        try {
            CardApp card = appService.updateScreenshoot(file, screenId);
            return ResponseEntity.ok(new ApiResponse("Success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @DeleteMapping("/card/delete/{screenId}/screenshot")
    public ResponseEntity<ApiResponse> deleteScreenshoot(@PathVariable Long screenId) {
        try {
            CardApp card = appService.deleteScreenshoot(screenId);
            if (card != null) {
                return ResponseEntity.ok(new ApiResponse("Delete screenshoot success", card));
            }
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
        return ResponseEntity.status(INSUFFICIENT_STORAGE).body(new ApiResponse("Screenshoot not found", INSUFFICIENT_STORAGE));
    }

    // <== ICON CARD ==>

    @PutMapping("/card/{cardId}/update/image")
    public ResponseEntity<ApiResponse> updateCardIcon(@RequestParam MultipartFile file, @PathVariable Long cardId) {
        try {
            CardApp card = appService.updateCardAppIcon(file, cardId);
            return ResponseEntity.ok(new ApiResponse("Success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @DeleteMapping("/card/{cardId}/delete/icon")
    public ResponseEntity<ApiResponse> deleteIconCard(@PathVariable Long cardId) {
        try {
            CardApp card = appService.deleteIconCard(cardId);
            return ResponseEntity.ok(new ApiResponse("Delete icon success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found icon", null));
        }
    }

    @PostMapping("/card/{cardId}/add/icon")
    public ResponseEntity<ApiResponse> addCardIcon(@RequestParam MultipartFile file, @PathVariable Long cardId) {
        try {
            CardApp card = appService.addCardIcon(file, cardId);
            return ResponseEntity.ok(new ApiResponse("Add icon success", card));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    // <== REVIEW ==>
    @PostMapping("/card/{cardId}/add/review")
    public ResponseEntity<ApiResponse> addReview(@RequestBody ReviewRequest request, @PathVariable Long cardId) {
        try {
            Review review = appService.addReviews(request, cardId);
            return ResponseEntity.ok(new ApiResponse("Review add", review));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @GetMapping("/card/{cardId}/get/review")
    public ResponseEntity<ApiResponse> getReviews(@PathVariable Long cardId) {
        try {
            List<Review> reviews = appService.getReviews(cardId);
            return ResponseEntity.ok(new ApiResponse("Success", reviews));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @PutMapping("/card/update/{reviewId}/review")
    public ResponseEntity<ApiResponse> updateReview(@RequestBody ReviewRequest request, @PathVariable Long reviewId) {
        try {
            Review review = appService.updateReviews(request, reviewId);
            return ResponseEntity.ok(new ApiResponse("Success", review));
        } catch (ReviewNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found review", null));
        }
    }

    @DeleteMapping("/card/delete/{reviewId}/review")
    public ResponseEntity<ApiResponse> deleteReview(@PathVariable Long reviewId) {
        try {
            Review review = appService.getReview(reviewId);
            if (review != null) {
                appService.deleteReview(reviewId);
                return ResponseEntity.ok(new ApiResponse("Delete success", review));
            }
        } catch (ReviewNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found review", null));
        }
        return ResponseEntity.status(INSUFFICIENT_STORAGE).body(new ApiResponse("Error delete review", null));
    }
}
