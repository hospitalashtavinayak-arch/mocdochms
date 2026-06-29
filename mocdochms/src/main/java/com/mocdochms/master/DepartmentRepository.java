package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

	Optional<Department> findByBranchIdAndDepartmentCodeAndActiveTrueAndDeletedFalse(
			Long branchId,
			String departmentCode);

	Optional<Department> findByBranchIdAndIdAndActiveTrueAndDeletedFalse(Long branchId, Long id);
}
