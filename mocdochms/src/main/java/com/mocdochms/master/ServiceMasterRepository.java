package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceMasterRepository extends JpaRepository<ServiceMaster, Long> {

	Optional<ServiceMaster> findByBranchIdAndIdAndActiveTrueAndDeletedFalse(Long branchId, Long id);
}
