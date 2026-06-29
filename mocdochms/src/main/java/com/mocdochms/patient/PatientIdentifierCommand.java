package com.mocdochms.patient;

public record PatientIdentifierCommand(
		String identifierType,
		String identifierValue,
		String maskedValue,
		boolean verified,
		boolean primaryIdentifier) {
}
