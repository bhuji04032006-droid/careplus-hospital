
package hospital_management.controller;

import hospital_management.entity.PharmacyEnquiry;
import hospital_management.repository.PharmacyEnquiryRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy")
public class PharmacyEnquiryController {

    private final PharmacyEnquiryRepository repository;

    public PharmacyEnquiryController(PharmacyEnquiryRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<?> submitEnquiry(
            @RequestBody PharmacyEnquiry enquiry) {

        if (enquiry.getPatientName() == null ||
            enquiry.getPatientName().isBlank() ||
            enquiry.getPhone() == null ||
            enquiry.getPhone().isBlank() ||
            enquiry.getMedicineName() == null ||
            enquiry.getMedicineName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please fill all required details.");
        }

        enquiry.setEnquiryDate(LocalDate.now());
        enquiry.setStatus("Pending");

        PharmacyEnquiry saved = repository.save(enquiry);

        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<PharmacyEnquiry>> getAllEnquiries() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        if (!List.of("Pending", "Contacted", "Completed").contains(status)) {
            return ResponseEntity.badRequest()
                    .body("Invalid status.");
        }

        return repository.findById(id)
                .map(enquiry -> {
                    enquiry.setStatus(status);
                    repository.save(enquiry);
                    return ResponseEntity.ok(enquiry);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
