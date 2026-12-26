package hospital_management.repository;

import hospital_management.entity.PharmacyEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PharmacyEnquiryRepository
        extends JpaRepository<PharmacyEnquiry, Long> {
}