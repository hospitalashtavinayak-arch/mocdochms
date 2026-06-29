package com.mocdochms.ipd;

public record AllocateBedCommand(
		Long admissionId,
		Long wardId,
		Long roomId,
		Long bedId,
		String reason,
		Long createdBy) {
}
