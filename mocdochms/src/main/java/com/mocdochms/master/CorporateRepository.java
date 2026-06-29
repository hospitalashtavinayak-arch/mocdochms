package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorporateRepository extends JpaRepository<Corporate, Long> {

	Optional<Corporate> findByBranchIdAndCorporateCodeAndActiveTrueAndDeletedFalse(
			Long branchId,
			String corporateCode);
}
