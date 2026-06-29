package com.mocdochms.opd;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

	Optional<Prescription> findFirstByOpdVisitIdAndDeletedFalseOrderByIdDesc(Long opdVisitId);

	List<Prescription> findByOpdVisitIdAndDeletedFalse(Long opdVisitId);
}
