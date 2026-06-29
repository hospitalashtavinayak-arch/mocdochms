package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ipd_vital_chart")
public class VitalChart {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	BigDecimal temperatureC;
	Integer pulsePerMin;
	Integer respiratoryRate;
	Integer systolicBp;
	Integer diastolicBp;
	BigDecimal spo2Percent;
	BigDecimal bloodSugarRandom;
	Integer painScore;
	Instant recordedAt = Instant.now();
	Long recordedBy;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
