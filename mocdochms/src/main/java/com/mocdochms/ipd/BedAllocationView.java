package com.mocdochms.ipd;

import java.time.Instant;

public record BedAllocationView(
		Long id,
		Long admissionId,
		Long patientId,
		Long wardId,
		Long roomId,
		Long bedId,
		Instant allocationStartAt,
		String allocationStatus) {

	static BedAllocationView from(BedAllocation allocation) {
		return new BedAllocationView(
				allocation.id,
				allocation.admissionId,
				allocation.patientId,
				allocation.wardId,
				allocation.roomId,
				allocation.bedId,
				allocation.allocationStartAt,
				allocation.allocationStatus);
	}
}
