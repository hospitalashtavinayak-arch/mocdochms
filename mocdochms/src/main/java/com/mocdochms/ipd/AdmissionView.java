package com.mocdochms.ipd;

import java.time.LocalDate;
import java.time.LocalTime;

public record AdmissionView(
		Long id,
		Long branchId,
		String ipdNo,
		Long patientId,
		Long patientCategoryId,
		String billingMode,
		Long corporateId,
		LocalDate admissionDate,
		LocalTime admissionTime,
		Long departmentId,
		Long admittingDoctorId,
		Long treatingDoctorId,
		Long currentWardId,
		Long currentRoomId,
		Long currentBedId,
		String admissionStatus,
		String billingStatus) {

	static AdmissionView from(Admission admission) {
		return new AdmissionView(
				admission.id,
				admission.branchId,
				admission.ipdNo,
				admission.patientId,
				admission.patientCategoryId,
				admission.billingMode,
				admission.corporateId,
				admission.admissionDate,
				admission.admissionTime,
				admission.departmentId,
				admission.admittingDoctorId,
				admission.treatingDoctorId,
				admission.currentWardId,
				admission.currentRoomId,
				admission.currentBedId,
				admission.admissionStatus,
				admission.billingStatus);
	}
}
