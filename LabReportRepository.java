
package hospital_management.repository;

import hospital_management.entity.LabReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LabReportRepository extends JpaRepository<LabReport, Integer> {

    List<LabReport> findByPatientEmail(String patientEmail);

}
