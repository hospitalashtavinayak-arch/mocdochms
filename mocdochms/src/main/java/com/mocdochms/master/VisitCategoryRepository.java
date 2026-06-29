package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitCategoryRepository extends JpaRepository<VisitCategory, Long> {

	Optional<VisitCategory> findByBranchIdAndIdAndActiveTrueAndDeletedFalse(Long branchId, Long id);
}
