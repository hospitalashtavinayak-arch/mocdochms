package com.mocdochms.ipd;

public record DischargeSummaryView(
		Long id,
		Long admissionId,
		String finalDiagnosis,
		String summaryStatus) {

	static DischargeSummaryView from(DischargeSummary summary) {
		return new DischargeSummaryView(summary.id, summary.admissionId, summary.finalDiagnosis, summary.summaryStatus);
	}
}
