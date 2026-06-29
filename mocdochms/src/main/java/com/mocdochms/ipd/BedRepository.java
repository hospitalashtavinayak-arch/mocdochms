package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BedRepository extends JpaRepository<Bed, Long> {
	Optional<Bed> findByIdAndBranchIdAndActiveTrueAndDeletedFalse(Long id, Long branchId);
}
