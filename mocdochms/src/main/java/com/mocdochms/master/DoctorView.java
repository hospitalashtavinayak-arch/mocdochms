package com.mocdochms.master;

public record DoctorView(
		Long id,
		Long branchId,
		String code,
		String name,
		Long departmentId,
		String qualification,
		String specialization,
		String mobile,
		boolean opdAllowed,
		boolean ipdAllowed,
		boolean active) {

	static DoctorView from(Doctor doctor) {
		return new DoctorView(
				doctor.getId(),
				doctor.getBranchId(),
				doctor.getDoctorCode(),
				doctor.getDisplayName(),
				doctor.getPrimaryDepartmentId(),
				doctor.getQualification(),
				doctor.getSpecialization(),
				doctor.getMobile(),
				doctor.isOpdAllowed(),
				doctor.isIpdAllowed(),
				doctor.isActive());
	}
}
