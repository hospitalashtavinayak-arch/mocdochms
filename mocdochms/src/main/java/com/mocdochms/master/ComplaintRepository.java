package com.mocdochms.master;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

	List<Complaint> findTop25ByBranchIdAndComplaintNameContainingIgnoreCaseAndActiveTrueAndDeletedFalseOrderBySortOrderAscComplaintNameAsc(
			Long branchId,
			String complaintName);

	List<Complaint> findByBranchIdAndDepartmentIdAndActiveTrueAndDeletedFalseOrderBySortOrderAscComplaintNameAsc(
			Long branchId,
			Long departmentId);
}
