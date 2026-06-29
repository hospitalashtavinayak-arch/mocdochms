package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralSourceRepository extends JpaRepository<ReferralSource, Long> {

	Optional<ReferralSource> findByBranchIdAndReferralCodeAndActiveTrueAndDeletedFalse(
			Long branchId,
			String referralCode);
}
