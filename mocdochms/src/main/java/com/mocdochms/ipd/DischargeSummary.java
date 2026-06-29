package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_discharge_summary")
public class DischargeSummary {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long treatingDoctorId;
	String admissionDiagnosis;
	String finalDiagnosis;
	String hospitalCourse;
	String proceduresDone;
	String investigationsSummary;
	String conditionOnDischarge;
	String dischargeAdvice;
	String followUpAdvice;
	String dischargeMedication;
	String summaryStatus = "DRAFT";
	Instant signedAt;
	Long signedBy;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;

	void ensureEditable() {
		if ("SIGNED".equals(summaryStatus)) {
			throw new IllegalStateException("SIGNED discharge summary cannot be edited directly");
		}
	}

	void sign(Long userId) {
		summaryStatus = "SIGNED";
		signedAt = Instant.now();
		signedBy = userId;
		updatedAt = Instant.now();
		updatedBy = userId;
	}
}
