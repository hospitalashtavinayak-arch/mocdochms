package com.mocdochms.opd;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAppointmentCommand(
		Long branchId,
		Long financialYearId,
		Long patientId,
		Long patientCategoryId,
		Long departmentId,
		Long doctorId,
		LocalDate appointmentDate,
		LocalTime startTime,
		LocalTime endTime,
		String appointmentType,
		String appointmentSource,
		String reason,
		String remarks,
		Long createdBy) {
}
