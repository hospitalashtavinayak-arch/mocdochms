package com.mocdochms.opd;

import java.time.LocalDate;
import java.time.LocalTime;

public record OpdVisitView(
		Long id,
		Long branchId,
		String opdNo,
		Long patientId,
		Long visitCategoryId,
		Long departmentId,
		Long doctorId,
		LocalDate visitDate,
		LocalTime visitTime,
		String visitStatus,
		String billingStatus,
		boolean emergency,
		Integer tokenNo,
		Long billId,
		QueueView queue) {

	static OpdVisitView from(OpdVisit visit, QueueView queue) {
		return new OpdVisitView(
				visit.getId(),
				visit.getBranchId(),
				visit.getOpdNo(),
				visit.getPatientId(),
				visit.getVisitCategoryId(),
				visit.getDepartmentId(),
				visit.getDoctorId(),
				visit.getVisitDate(),
				visit.getVisitTime(),
				visit.getVisitStatus(),
				visit.getBillingStatus(),
				visit.isEmergencyFlag(),
				visit.getTokenNo(),
				visit.getBillId(),
				queue);
	}
}
