package com.mocdochms.patient;

public record EmergencyContactCommand(
		String contactName,
		String relation,
		String mobile,
		String alternateMobile,
		String address) {
}
