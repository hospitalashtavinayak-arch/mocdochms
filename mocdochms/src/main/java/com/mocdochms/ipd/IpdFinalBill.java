package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ipd_final_bill")
public class IpdFinalBill {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long billId;
	BigDecimal grossAmount = BigDecimal.ZERO;
	BigDecimal netAmount = BigDecimal.ZERO;
	BigDecimal advanceAdjusted = BigDecimal.ZERO;
	BigDecimal dueAmount = BigDecimal.ZERO;
	String finalBillStatus = "GENERATED";
	Instant generatedAt = Instant.now();
	Long generatedBy;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
