
package hospital_management.controller;

import hospital_management.entity.Patient;
import hospital_management.repository.PatientRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientRepository repository;
    private final PasswordEncoder passwordEncoder;

    public PatientController(
            PatientRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerPatient(@RequestBody Patient patient) {

        if (patient.getFullName() == null ||
                patient.getFullName().isBlank() ||
                patient.getEmail() == null ||
                patient.getEmail().isBlank() ||
                patient.getPhone() == null ||
                patient.getPhone().isBlank() ||
                patient.getPassword() == null ||
                patient.getPassword().length() < 6) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please enter valid details. Password must be at least 6 characters."));
        }

        if (repository.existsByEmail(patient.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered."));
        }

        patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        repository.save(patient);

        return ResponseEntity.ok(
                Map.of("message", "Registration successful!")
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login first."));
        }

        Patient patient = repository.findByEmail(authentication.getName())
                .orElse(null);

        if (patient == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "id", patient.getId(),
                "fullName", patient.getFullName(),
                "email", patient.getEmail(),
                "phone", patient.getPhone(),
                "createdAt", patient.getCreatedAt().toString()
        ));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(
            @RequestBody Map<String, String> details,
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login first."));
        }

        Patient patient = repository.findByEmail(authentication.getName())
                .orElse(null);

        if (patient == null) {
            return ResponseEntity.notFound().build();
        }

        String name = details.get("fullName");
        String email = details.get("email");
        String phone = details.get("phone");

        if (name == null || name.isBlank() ||
                email == null || email.isBlank() ||
                phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "All fields are required."));
        }

        if (!patient.getEmail().equals(email) &&
                repository.existsByEmail(email)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered."));
        }

        patient.setFullName(name.trim());
        patient.setEmail(email.trim());
        patient.setPhone(phone.trim());

        repository.save(patient);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully!",
                "fullName", patient.getFullName(),
                "email", patient.getEmail(),
                "phone", patient.getPhone()
        ));
    }

    // SAVE MEDICAL HISTORY

    @PutMapping("/medical-history")
    public ResponseEntity<?> saveMedicalHistory(
            @RequestBody Map<String, String> details,
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login first."));
        }

        Patient patient = repository.findByEmail(authentication.getName())
                .orElse(null);

        if (patient == null) {
            return ResponseEntity.notFound().build();
        }

        patient.setMedicalConditions(details.get("medicalConditions"));
        patient.setPreviousSurgeries(details.get("previousSurgeries"));
        patient.setKnownAllergies(details.get("knownAllergies"));
        patient.setCurrentMedicines(details.get("currentMedicines"));
        patient.setFamilyHistory(details.get("familyHistory"));

        repository.save(patient);

        return ResponseEntity.ok(
                Map.of("message", "Medical history saved successfully!")
        );
    }

    // LOAD MEDICAL HISTORY

    @GetMapping("/medical-history")
    public ResponseEntity<?> getMedicalHistory(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login first."));
        }

        Patient patient = repository.findByEmail(authentication.getName())
                .orElse(null);

        if (patient == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "medicalConditions", patient.getMedicalConditions() == null ? "" : patient.getMedicalConditions(),
                "previousSurgeries", patient.getPreviousSurgeries() == null ? "" : patient.getPreviousSurgeries(),
                "knownAllergies", patient.getKnownAllergies() == null ? "" : patient.getKnownAllergies(),
                "currentMedicines", patient.getCurrentMedicines() == null ? "" : patient.getCurrentMedicines(),
                "familyHistory", patient.getFamilyHistory() == null ? "" : patient.getFamilyHistory()
        ));
    }
}
