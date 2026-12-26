
package hospital_management.controller;

import hospital_management.entity.LabReport;
import hospital_management.repository.LabReportRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lab-reports")
public class LabReportController {

    @Autowired
    private LabReportRepository labReportRepository;

    // Doctor adds a lab report
    @PostMapping("/add")
    public ResponseEntity<?> addReport(
            @RequestBody LabReport report) {

        LabReport savedReport = labReportRepository.save(report);

        return ResponseEntity.ok(
            Map.of("message", "Lab report added successfully",
                   "reportId", savedReport.getId())
        );
    }

    // Patient views their own lab reports
    @GetMapping("/my-reports")
    public ResponseEntity<?> getMyReports(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login first"));
        }

        List<LabReport> reports =
                labReportRepository.findByPatientEmail(principal.getName());

        return ResponseEntity.ok(reports);
    }
}
