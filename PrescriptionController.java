
package hospital_management.controller;

import hospital_management.entity.Doctor;
import hospital_management.entity.Prescription;
import hospital_management.repository.DoctorRepository;
import hospital_management.repository.PrescriptionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    // Doctor adds prescription
    @PostMapping("/add")
    public ResponseEntity<?> addPrescription(
            @RequestBody Prescription prescription,
            Principal principal) {

        Doctor doctor = doctorRepository.findByEmail(principal.getName())
                .orElse(null);

        if (doctor == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Doctor not found"));
        }

        prescription.setDoctorName(doctor.getDoctorName());

        Prescription saved =
                prescriptionRepository.save(prescription);

        return ResponseEntity.ok(Map.of(
                "message", "Prescription saved successfully",
                "prescriptionId", saved.getId()
        ));
    }

    // Patient views their prescriptions
    @GetMapping("/my-prescriptions")
    public ResponseEntity<List<Prescription>> getMyPrescriptions(
            Principal principal) {

        List<Prescription> prescriptions =
                prescriptionRepository.findByPatientEmail(principal.getName());

        return ResponseEntity.ok(prescriptions);
    }
}
