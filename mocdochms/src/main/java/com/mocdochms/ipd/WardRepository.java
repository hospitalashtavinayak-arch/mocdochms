package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WardRepository extends JpaRepository<Ward, Long> {
	Optional<Ward> findByIdAndBranchIdAndActiveTrueAndDeletedFalse(Long id, Long branchId);
}
