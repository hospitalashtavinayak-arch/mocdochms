package com.mocdochms.ipd;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "ipd_service_posting")
public class IpdCharge {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	LocalDate chargeDate = LocalDate.now();
	LocalTime chargeTime = LocalTime.now();
	String sourceModule = "IPD";
	String sourceEntityName;
	Long sourceEntityId;
	Long serviceId;
	String serviceCode;
	@Column(nullable = false)
	String serviceName;
	Long doctorId;
	Long departmentId;
	@Column(nullable = false, precision = 12, scale = 2)
	BigDecimal quantity = BigDecimal.ONE;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal rate = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal grossAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal discountAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal taxableAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal taxAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	BigDecimal netAmount = BigDecimal.ZERO;
	Long billId;
	Long billLineId;
	String chargeStatus = "UNBILLED";
	String remarks;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;

	static IpdCharge from(AddIpdChargeCommand command, Admission admission) {
		IpdCharge charge = new IpdCharge();
		charge.branchId = command.branchId() == null ? admission.branchId : command.branchId();
		charge.admissionId = admission.id;
		charge.patientId = command.patientId() == null ? admission.patientId : command.patientId();
		charge.sourceModule = command.sourceModule() == null ? "IPD" : command.sourceModule();
		charge.sourceEntityName = command.sourceEntityName();
		charge.sourceEntityId = command.sourceEntityId();
		charge.serviceId = command.serviceId();
		charge.serviceCode = command.serviceCode();
		charge.serviceName = command.serviceName();
		charge.doctorId = command.doctorId();
		charge.departmentId = command.departmentId();
		charge.quantity = command.quantity() == null ? BigDecimal.ONE : command.quantity();
		charge.rate = command.rate() == null ? BigDecimal.ZERO : command.rate();
		charge.discountAmount = command.discountAmount() == null ? BigDecimal.ZERO : command.discountAmount();
		charge.taxAmount = command.taxAmount() == null ? BigDecimal.ZERO : command.taxAmount();
		charge.remarks = command.remarks();
		charge.createdBy = command.createdBy();
		charge.calculate();
		return charge;
	}

	void calculate() {
		grossAmount = quantity.multiply(rate);
		taxableAmount = grossAmount.subtract(discountAmount);
		if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
			taxableAmount = BigDecimal.ZERO;
		}
		netAmount = taxableAmount.add(taxAmount);
	}

	void markBilled(Long billId) {
		this.billId = billId;
		this.chargeStatus = "BILLED";
		this.updatedAt = Instant.now();
	}
}
