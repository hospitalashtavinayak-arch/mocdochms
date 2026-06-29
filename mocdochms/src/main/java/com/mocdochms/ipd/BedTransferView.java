package com.mocdochms.ipd;

import java.time.Instant;

public record BedTransferView(
		Long id,
		Long admissionId,
		Long fromBedId,
		Long toBedId,
		Instant transferAt,
		String transferStatus) {

	static BedTransferView from(BedTransfer transfer) {
		return new BedTransferView(
				transfer.id,
				transfer.admissionId,
				transfer.fromBedId,
				transfer.toBedId,
				transfer.transferAt,
				transfer.transferStatus);
	}
}
