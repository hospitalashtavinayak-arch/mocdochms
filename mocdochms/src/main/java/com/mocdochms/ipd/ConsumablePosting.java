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
@Table(name = "ipd_consumable_posting")
public class ConsumablePosting {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long itemId;
	String itemCode;
	String itemName;
	BigDecimal quantity = BigDecimal.ONE;
	BigDecimal rate = BigDecimal.ZERO;
	BigDecimal netAmount = BigDecimal.ZERO;
	LocalDate postingDate = LocalDate.now();
	String postingStatus = "UNBILLED";
	Long billId;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
