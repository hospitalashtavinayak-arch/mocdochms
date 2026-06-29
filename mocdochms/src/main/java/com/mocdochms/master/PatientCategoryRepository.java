package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientCategoryRepository extends JpaRepository<PatientCategory, Long> {

	Optional<PatientCategory> findByBranchIdAndIdAndActiveTrueAndDeletedFalse(Long branchId, Long id);
}
