package com.mocdochms.ipd;

public record TransferBedCommand(
		Long admissionId,
		Long toWardId,
		Long toRoomId,
		Long toBedId,
		String transferReason,
		Long createdBy) {
}
