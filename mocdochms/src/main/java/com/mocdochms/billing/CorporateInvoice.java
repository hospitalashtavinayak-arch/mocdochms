package com.mocdochms.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "corporate_invoice")
public class CorporateInvoice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String invoiceNo;
	@Column(nullable = false)
	private Long corporateId;
	@Column(nullable = false)
	private LocalDate invoiceDate = LocalDate.now();
	@Column(nullable = false)
	private LocalDate fromDate;
	@Column(nullable = false)
	private LocalDate toDate;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal grossAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal netAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal receivedAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueAmount = BigDecimal.ZERO;
	@Column(nullable = false, length = 40)
	private String invoiceStatus = "DRAFT";
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
}
