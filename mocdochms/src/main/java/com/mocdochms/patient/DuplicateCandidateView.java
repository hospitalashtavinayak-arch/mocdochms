package com.mocdochms.patient;

import java.math.BigDecimal;

public record DuplicateCandidateView(
		Long id,
		Long primaryPatientId,
		Long duplicatePatientId,
		BigDecimal matchScore,
		String matchReason,
		String reviewStatus) {

	static DuplicateCandidateView from(PatientDuplicateCandidate candidate) {
		return new DuplicateCandidateView(
				candidate.getId(),
				candidate.getPrimaryPatientId(),
				candidate.getDuplicatePatientId(),
				candidate.getMatchScore(),
				candidate.getMatchReason(),
				candidate.getReviewStatus());
	}
}
