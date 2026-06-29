package com.mocdochms.opd;

import java.time.LocalDate;

public record QueueView(
		Long id,
		Long opdVisitId,
		Long patientId,
		Long doctorId,
		LocalDate queueDate,
		Integer tokenNo,
		Integer queuePriority,
		String queueStatus) {

	static QueueView from(OpdQueue queue) {
		return new QueueView(
				queue.getId(),
				queue.getOpdVisitId(),
				queue.getPatientId(),
				queue.getDoctorId(),
				queue.getQueueDate(),
				queue.getTokenNo(),
				queue.getQueuePriority(),
				queue.getQueueStatus());
	}
}
