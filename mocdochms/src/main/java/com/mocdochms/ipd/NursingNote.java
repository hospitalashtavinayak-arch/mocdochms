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
@Table(name = "ipd_nursing_note")
public class NursingNote {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	LocalDate noteDate = LocalDate.now();
	LocalTime noteTime = LocalTime.now();
	String noteType = "GENERAL";
	String noteText;
	Long recordedBy;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
