
package hospital_management.controller;

import hospital_management.entity.Doctor;
import hospital_management.repository.DoctorRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> registerDoctor(@RequestBody Doctor doctor) {

        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Doctor already exists"));
        }

        doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));

        doctorRepository.save(doctor);

        return ResponseEntity.ok(
                Map.of("message", "Doctor registered successfully")
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginDoctor(@RequestBody Map<String, String> data) {

        String email = data.get("email");
        String password = data.get("password");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElse(null);

        if (doctor == null ||
                !passwordEncoder.matches(password, doctor.getPassword())) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid email or password"));
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "Doctor login successful",
                        "doctorId", doctor.getId(),
                        "doctorName", doctor.getDoctorName(),
                        "email", doctor.getEmail()
                )
        );
    }

    // TEMPORARY LOCAL DEVELOPMENT PASSWORD RESET
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> data) {

        String email = data.get("email");
        String newPassword = data.get("newPassword");

        if (email == null || newPassword == null ||
                newPassword.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Enter email and password (minimum 8 characters)"));
        }

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElse(null);

        if (doctor == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Doctor not found"));
        }

        doctor.setPassword(passwordEncoder.encode(newPassword));
        doctorRepository.save(doctor);

        return ResponseEntity.ok(
                Map.of("message", "Doctor password updated successfully")
        );
    }
}
