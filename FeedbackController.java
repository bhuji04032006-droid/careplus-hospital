
package hospital_management.controller;

import hospital_management.entity.Feedback;
import hospital_management.repository.FeedbackRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    public FeedbackController(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody Feedback feedback) {

        if (feedback.getPatientName() == null ||
            feedback.getPatientName().isBlank() ||
            feedback.getDoctor() == null ||
            feedback.getDoctor().isBlank() ||
            feedback.getRating() < 1 ||
            feedback.getRating() > 5 ||
            feedback.getComments() == null ||
            feedback.getComments().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please provide valid feedback details.");
        }

        feedback.setFeedbackDate(LocalDate.now());

        Feedback savedFeedback = feedbackRepository.save(feedback);

        return ResponseEntity.ok(savedFeedback);
    }

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackRepository.findAll());
    }
}
