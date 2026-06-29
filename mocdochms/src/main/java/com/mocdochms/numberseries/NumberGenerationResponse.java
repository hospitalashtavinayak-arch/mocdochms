package com.mocdochms.numberseries;

public record NumberGenerationResponse(
		String generatedNumber,
		long sequenceValue,
		String prefix,
		String fyCode,
		String documentType) {
}
