package com.mocdochms.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillView(
		Long id,
		Long branchId,
		String billNo,
		String billType,
		String billCategory,
		Long patientId,
		LocalDate billDate,
		BigDecimal grossAmount,
		BigDecimal discountAmount,
		BigDecimal taxAmount,
		BigDecimal netAmount,
		BigDecimal paidAmount,
		BigDecimal advanceAdjusted,
		BigDecimal dueAmount,
		String billStatus,
		String paymentStatus) {

	static BillView from(Bill bill) {
		return new BillView(
				bill.getId(),
				bill.getBranchId(),
				bill.getBillNo(),
				bill.getBillType(),
				bill.getBillCategory(),
				bill.getPatientId(),
				bill.getBillDate(),
				bill.getGrossAmount(),
				bill.getDiscountAmount(),
				bill.getTaxAmount(),
				bill.getNetAmount(),
				bill.getPaidAmount(),
				bill.getAdvanceAdjusted(),
				bill.getDueAmount(),
				bill.getBillStatus(),
				bill.getPaymentStatus());
	}
}
