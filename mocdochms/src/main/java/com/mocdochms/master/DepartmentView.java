package com.mocdochms.master;

public record DepartmentView(
		Long id,
		Long branchId,
		String code,
		String name,
		String type,
		boolean opdEnabled,
		boolean ipdEnabled,
		boolean active) {

	static DepartmentView from(Department department) {
		return new DepartmentView(
				department.getId(),
				department.getBranchId(),
				department.getDepartmentCode(),
				department.getDepartmentName(),
				department.getDepartmentType(),
				department.isOpdEnabled(),
				department.isIpdEnabled(),
				department.isActive());
	}
}
