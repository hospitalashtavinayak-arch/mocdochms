package com.mocdochms.opd;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentView(
		Long id,
		Long branchId,
		String appointmentNo,
		Long patientId,
		Long departmentId,
		Long doctorId,
		LocalDate appointmentDate,
		LocalTime startTime,
		LocalTime endTime,
		String appointmentStatus) {

	static AppointmentView from(Appointment appointment) {
		return new AppointmentView(
				appointment.getId(),
				appointment.getBranchId(),
				appointment.getAppointmentNo(),
				appointment.getPatientId(),
				appointment.getDepartmentId(),
				appointment.getDoctorId(),
				appointment.getAppointmentDate(),
				appointment.getStartTime(),
				appointment.getEndTime(),
				appointment.getAppointmentStatus());
	}
}
