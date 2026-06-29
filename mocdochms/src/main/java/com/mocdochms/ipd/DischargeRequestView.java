package com.mocdochms.ipd;

public record DischargeRequestView(
		Long id,
		Long admissionId,
		String dischargeType,
		String requestStatus) {

	static DischargeRequestView from(DischargeRequest request) {
		return new DischargeRequestView(request.id, request.admissionId, request.dischargeType, request.requestStatus);
	}
}
