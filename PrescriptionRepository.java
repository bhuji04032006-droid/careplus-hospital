
package hospital_management.repository;

import hospital_management.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    List<Prescription> findByPatientEmail(String patientEmail);

    List<Prescription> findByDoctorName(String doctorName);
}
