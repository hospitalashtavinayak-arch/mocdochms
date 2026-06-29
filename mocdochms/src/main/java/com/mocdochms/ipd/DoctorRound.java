package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "ipd_doctor_visit")
public class DoctorRound {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long doctorId;
	LocalDate roundDate = LocalDate.now();
	LocalTime roundTime = LocalTime.now();
	String roundType = "ROUTINE";
	String clinicalNote;
	String treatmentAdvice;
	boolean chargeRequired = true;
	Long ipdChargeId;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
