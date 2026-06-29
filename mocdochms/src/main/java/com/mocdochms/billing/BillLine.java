package com.mocdochms.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Entity
@Table(name = "bill_line")
public class BillLine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false)
	private int lineNo;
	@Column(nullable = false, length = 40)
	private String sourceModule;
	private String sourceEntityName;
	private Long sourceEntityId;
	private Long serviceId;
	private String serviceCode;
	@Column(nullable = false, length = 250)
	private String serviceName;
	private Long doctorId;
	private Long departmentId;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal quantity = BigDecimal.ONE;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rate = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal grossAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal discountPercent = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxableAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal taxPercent = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal netAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal patientPayableAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal payerPayableAmount = BigDecimal.ZERO;
	@Column(nullable = false, length = 40)
	private String lineStatus = "ACTIVE";
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;

	public void calculate() {
		grossAmount = quantity.multiply(rate).setScale(2, RoundingMode.HALF_UP);
		discountAmount = grossAmount.multiply(discountPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
		taxableAmount = grossAmount.subtract(discountAmount);
		taxAmount = taxableAmount.multiply(taxPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
		netAmount = taxableAmount.add(taxAmount);
		patientPayableAmount = netAmount;
	}

	public Long getId() { return id; }
	public Long getBillId() { return billId; }
	public BigDecimal getGrossAmount() { return grossAmount; }
	public BigDecimal getDiscountAmount() { return discountAmount; }
	public BigDecimal getTaxableAmount() { return taxableAmount; }
	public BigDecimal getTaxAmount() { return taxAmount; }
	public BigDecimal getNetAmount() { return netAmount; }
	public String getLineStatus() { return lineStatus; }

	public void setBillId(Long billId) { this.billId = billId; }
	public void setLineNo(int lineNo) { this.lineNo = lineNo; }
	public void setSourceModule(String sourceModule) { this.sourceModule = sourceModule; }
	public void setSourceEntityName(String sourceEntityName) { this.sourceEntityName = sourceEntityName; }
	public void setSourceEntityId(Long sourceEntityId) { this.sourceEntityId = sourceEntityId; }
	public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
	public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }
	public void setServiceName(String serviceName) { this.serviceName = serviceName; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
	public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
	public void setRate(BigDecimal rate) { this.rate = rate; }
	public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
	public void setTaxPercent(BigDecimal taxPercent) { this.taxPercent = taxPercent; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
