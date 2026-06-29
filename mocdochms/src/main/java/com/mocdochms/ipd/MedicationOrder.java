package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "ipd_medication_order")
public class MedicationOrder {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long doctorId;
	Long itemId;
	String medicineName;
	String dosage;
	String frequency;
	String route;
	Integer durationDays;
	BigDecimal orderedQuantity;
	LocalDate orderDate = LocalDate.now();
	String orderStatus = "ACTIVE";
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
