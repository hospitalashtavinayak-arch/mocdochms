package com.mocdochms.opd;

import java.util.List;

public record StartOpdVisitCommand(
		Long branchId,
		Long patientId,
		Long appointmentId,
		Long visitCategoryId,
		Long parentOpdVisitId,
		Long departmentId,
		Long doctorId,
		Long referralSourceId,
		Long patientCategoryId,
		String billingMode,
		Long corporateId,
		Long corporateAgreementId,
		Boolean medicoLegalFlag,
		List<ComplaintCommand> complaints,
		Long createdBy) {
}
