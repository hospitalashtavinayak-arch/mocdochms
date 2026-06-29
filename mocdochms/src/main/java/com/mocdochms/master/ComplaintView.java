package com.mocdochms.master;

public record ComplaintView(
		Long id,
		Long branchId,
		String code,
		String name,
		Long departmentId,
		String group,
		boolean severityApplicable,
		boolean durationRequired,
		boolean active) {

	static ComplaintView from(Complaint complaint) {
		return new ComplaintView(
				complaint.getId(),
				complaint.getBranchId(),
				complaint.getComplaintCode(),
				complaint.getComplaintName(),
				complaint.getDepartmentId(),
				complaint.getComplaintGroup(),
				complaint.isSeverityApplicable(),
				complaint.isDurationRequired(),
				complaint.isActive());
	}
}
