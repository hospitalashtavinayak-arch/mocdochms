package com.mocdochms.master;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	Optional<Doctor> findByBranchIdAndDoctorCodeAndActiveTrueAndDeletedFalse(
			Long branchId,
			String doctorCode);

	Optional<Doctor> findByBranchIdAndIdAndActiveTrueAndDeletedFalse(Long branchId, Long id);

	List<Doctor> findByBranchIdAndPrimaryDepartmentIdAndActiveTrueAndDeletedFalseOrderByDisplayNameAsc(
			Long branchId,
			Long primaryDepartmentId);
}
