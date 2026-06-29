package com.mocdochms.billing;

import com.mocdochms.numberseries.NumberGenerationRequest;
import com.mocdochms.numberseries.NumberSeriesService;
import com.mocdochms.opd.OpdBillCreatedEvent;
import com.mocdochms.patient.PatientPublicApi;
import com.mocdochms.patient.PatientView;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BillingPublicApiService implements BillingPublicApi {

	private final BillRepository billRepository;
	private final BillLineRepository billLineRepository;
	private final ReceiptRepository receiptRepository;
	private final PatientAdvanceRepository patientAdvanceRepository;
	private final PaymentAllocationRepository paymentAllocationRepository;
	private final DiscountRequestRepository discountRequestRepository;
	private final RefundRepository refundRepository;
	private final BillCancellationRequestRepository cancellationRequestRepository;
	private final NumberSeriesService numberSeriesService;
	private final PatientPublicApi patientPublicApi;
	private final ApplicationEventPublisher eventPublisher;

	public BillingPublicApiService(
			BillRepository billRepository,
			BillLineRepository billLineRepository,
			ReceiptRepository receiptRepository,
			PatientAdvanceRepository patientAdvanceRepository,
			PaymentAllocationRepository paymentAllocationRepository,
			DiscountRequestRepository discountRequestRepository,
			RefundRepository refundRepository,
			BillCancellationRequestRepository cancellationRequestRepository,
			NumberSeriesService numberSeriesService,
			PatientPublicApi patientPublicApi,
			ApplicationEventPublisher eventPublisher) {
		this.billRepository = billRepository;
		this.billLineRepository = billLineRepository;
		this.receiptRepository = receiptRepository;
		this.patientAdvanceRepository = patientAdvanceRepository;
		this.paymentAllocationRepository = paymentAllocationRepository;
		this.discountRequestRepository = discountRequestRepository;
		this.refundRepository = refundRepository;
		this.cancellationRequestRepository = cancellationRequestRepository;
		this.numberSeriesService = numberSeriesService;
		this.patientPublicApi = patientPublicApi;
		this.eventPublisher = eventPublisher;
	}

	@Override
	public BillView createDraftBill(CreateBillCommand command) {
		validatePatient(command.patientId());
		Bill bill = new Bill();
		bill.setBranchId(command.branchId());
		bill.setFinancialYearId(command.financialYearId());
		bill.setBillNo(draftNumber("BILL"));
		bill.setBillType(command.billType());
		bill.setBillCategory(command.billCategory() == null ? "REGULAR" : command.billCategory());
		bill.setPatientId(command.patientId());
		bill.setOpdVisitId(command.opdVisitId());
		bill.setIpdAdmissionId(command.ipdAdmissionId());
		bill.setPharmacySaleId(command.pharmacySaleId());
		bill.setPatientCategoryId(command.patientCategoryId());
		bill.setCorporateId(command.corporateId());
		bill.setTariffPlanId(command.tariffPlanId());
		bill.setBillDate(command.billDate() == null ? LocalDate.now() : command.billDate());
		bill.setCreatedBy(command.createdBy());
		Bill saved = billRepository.save(bill);
		if (saved.getOpdVisitId() != null) {
			eventPublisher.publishEvent(new OpdBillCreatedEvent(
					saved.getBranchId(),
					saved.getOpdVisitId(),
					saved.getId(),
					saved.getBillNo()));
		}
		return BillView.from(saved);
	}

	@Override
	public BillView addBillLine(AddBillLineCommand command) {
		Bill bill = findEditableBill(command.billId());
		BillLine line = new BillLine();
		line.setBillId(command.billId());
		line.setLineNo(billLineRepository.countByBillIdAndDeletedFalse(command.billId()) + 1);
		line.setSourceModule(command.sourceModule());
		line.setSourceEntityName(command.sourceEntityName());
		line.setSourceEntityId(command.sourceEntityId());
		line.setServiceId(command.serviceId());
		line.setServiceCode(command.serviceCode());
		line.setServiceName(command.serviceName());
		line.setDoctorId(command.doctorId());
		line.setDepartmentId(command.departmentId());
		line.setQuantity(defaultAmount(command.quantity(), BigDecimal.ONE));
		line.setRate(defaultAmount(command.rate(), BigDecimal.ZERO));
		line.setDiscountPercent(defaultAmount(command.discountPercent(), BigDecimal.ZERO));
		line.setTaxPercent(defaultAmount(command.taxPercent(), BigDecimal.ZERO));
		line.setCreatedBy(command.createdBy());
		line.calculate();
		billLineRepository.save(line);
		recalculateBill(bill);
		return BillView.from(billRepository.save(bill));
	}

	@Override
	public BillView finalizeBill(Long billId) {
		Bill bill = findEditableBill(billId);
		recalculateBill(bill);
		bill.markFinalized(null);
		Bill saved = billRepository.save(bill);
		saved.setBillNo(numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				saved.getBranchId(),
				"FINAL_BILL",
				"BILLING",
				"billing.bill",
				saved.getId(),
				null, null, null, null, null,
				null,
				null,
				null)).generatedNumber());
		saved = billRepository.save(saved);
		eventPublisher.publishEvent(new BillFinalizedEvent(
				saved.getBranchId(),
				saved.getId(),
				saved.getBillNo(),
				saved.getNetAmount(),
				saved.getPatientId()));
		return BillView.from(saved);
	}

	@Override
	public ReceiptView receivePayment(ReceivePaymentCommand command) {
		validatePatient(command.patientId());
		Receipt receipt = new Receipt();
		receipt.setBranchId(command.branchId());
		receipt.setFinancialYearId(command.financialYearId());
		receipt.setReceiptNo(draftNumber("RCP"));
		receipt.setPatientId(command.patientId());
		receipt.setCorporateId(command.corporateId());
		receipt.setReceiptDate(command.receiptDate() == null ? LocalDate.now() : command.receiptDate());
		receipt.setReceiptType(command.receiptType() == null ? "BILL_PAYMENT" : command.receiptType());
		receipt.setAmount(command.amount());
		receipt.setPaymentMode(command.paymentMode());
		receipt.setPaymentReferenceNo(command.paymentReferenceNo());
		receipt.setBankName(command.bankName());
		receipt.setCardLast4(command.cardLast4());
		receipt.setUpiId(command.upiId());
		receipt.setCreatedBy(command.createdBy());
		Receipt saved = receiptRepository.save(receipt);
		saved.setReceiptNo(numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				saved.getBranchId(),
				"RECEIPT",
				"BILLING",
				"billing.receipt",
				saved.getId(),
				null, null, null, null, null,
				command.createdBy(),
				null,
				null)).generatedNumber());
		saved = receiptRepository.save(saved);
		eventPublisher.publishEvent(new ReceiptCreatedEvent(
				saved.getBranchId(),
				saved.getId(),
				saved.getReceiptNo(),
				saved.getAmount(),
				saved.getPaymentMode()));
		return ReceiptView.from(saved);
	}

	@Override
	public ReceiptView receiveIpdAdvance(ReceiveIpdAdvanceCommand command) {
		ReceiptView receiptView = receivePayment(new ReceivePaymentCommand(
				command.branchId(),
				command.financialYearId(),
				command.patientId(),
				null,
				"ADVANCE",
				command.amount(),
				command.paymentMode() == null ? "CASH" : command.paymentMode(),
				command.paymentReferenceNo(),
				null,
				null,
				null,
				command.receiptDate(),
				command.createdBy()));
		PatientAdvance advance = new PatientAdvance();
		advance.setBranchId(command.branchId());
		advance.setFinancialYearId(command.financialYearId());
		advance.setAdvanceNo(numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				command.branchId(),
				"ADVANCE_RECEIPT",
				"BILLING",
				"billing.patient_advance",
				receiptView.id(),
				null, null, null, null, null,
				command.createdBy(),
				null,
				null)).generatedNumber());
		advance.setPatientId(command.patientId());
		advance.setIpdAdmissionId(command.ipdAdmissionId());
		advance.setReceiptId(receiptView.id());
		advance.setAdvanceDate(command.receiptDate() == null ? LocalDate.now() : command.receiptDate());
		advance.setAdvanceAmount(command.amount());
		advance.setBalanceAmount(command.amount());
		advance.setRemarks(command.remarks());
		advance.setCreatedBy(command.createdBy());
		patientAdvanceRepository.save(advance);
		return receiptView;
	}

	@Override
	public void allocatePayment(Long receiptId, List<PaymentAllocationCommand> allocations) {
		Receipt receipt = receiptRepository.findByIdAndDeletedFalse(receiptId)
				.orElseThrow(() -> new IllegalArgumentException("Receipt not found: " + receiptId));
		BigDecimal existing = paymentAllocationRepository.sumAllocatedForReceipt(receiptId);
		BigDecimal requested = allocations.stream()
				.map(PaymentAllocationCommand::allocatedAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		if (existing.add(requested).compareTo(receipt.getAmount()) > 0) {
			throw new IllegalArgumentException("Receipt allocation cannot exceed receipt amount");
		}
		for (PaymentAllocationCommand command : allocations) {
			Bill bill = billRepository.findByIdAndDeletedFalse(command.billId())
					.orElseThrow(() -> new IllegalArgumentException("Bill not found: " + command.billId()));
			PaymentAllocation allocation = new PaymentAllocation();
			allocation.setReceiptId(receiptId);
			allocation.setBillId(command.billId());
			allocation.setAllocatedAmount(command.allocatedAmount());
			allocation.setCreatedBy(command.createdBy());
			paymentAllocationRepository.save(allocation);
			bill.applyPayment(command.allocatedAmount());
			billRepository.save(bill);
		}
	}

	@Override
	public Long requestDiscount(DiscountRequestCommand command) {
		DiscountRequest request = new DiscountRequest();
		request.setBranchId(command.branchId());
		request.setBillId(command.billId());
		request.setRequestedDiscountType(command.requestedDiscountType());
		request.setRequestedValue(command.requestedValue());
		request.setRequestedAmount(command.requestedAmount());
		request.setReason(command.reason());
		request.setWorkflowInstanceId(command.workflowInstanceId());
		request.setRequestedBy(command.requestedBy());
		return discountRequestRepository.save(request).getId();
	}

	@Override
	public Long requestRefund(RefundRequestCommand command) {
		validatePatient(command.patientId());
		Refund refund = new Refund();
		refund.setBranchId(command.branchId());
		refund.setFinancialYearId(command.financialYearId());
		refund.setRefundNo(draftNumber("REF"));
		refund.setPatientId(command.patientId());
		refund.setBillId(command.billId());
		refund.setReceiptId(command.receiptId());
		refund.setPatientAdvanceId(command.patientAdvanceId());
		refund.setRefundDate(command.refundDate() == null ? LocalDate.now() : command.refundDate());
		refund.setRefundAmount(command.refundAmount());
		refund.setRefundMode(command.refundMode());
		refund.setReason(command.reason());
		refund.setWorkflowInstanceId(command.workflowInstanceId());
		refund.setRequestedBy(command.requestedBy());
		Refund saved = refundRepository.save(refund);
		saved.setRefundNo(numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				command.branchId(), "REFUND", "BILLING", "billing.refund", saved.getId(),
				null, null, null, null, null, command.requestedBy(), null, null)).generatedNumber());
		return refundRepository.save(saved).getId();
	}

	@Override
	public Long requestBillCancellation(BillCancellationCommand command) {
		BillCancellationRequest request = new BillCancellationRequest();
		request.setBranchId(command.branchId());
		request.setBillId(command.billId());
		request.setCancellationReason(command.cancellationReason());
		request.setWorkflowInstanceId(command.workflowInstanceId());
		request.setRequestedBy(command.requestedBy());
		return cancellationRequestRepository.save(request).getId();
	}

	@Override
	@Transactional(readOnly = true)
	public PatientOutstandingView getPatientOutstanding(Long patientId) {
		return new PatientOutstandingView(patientId, billRepository.sumPatientOutstanding(patientId));
	}

	@Override
	@Transactional(readOnly = true)
	public BigDecimal getIpdCurrentOutstanding(Long admissionId) {
		return billRepository.sumIpdOutstanding(admissionId);
	}

	@Override
	@Transactional(readOnly = true)
	public BigDecimal getIpdAdvanceBalance(Long admissionId) {
		return patientAdvanceRepository.sumIpdAdvanceBalance(admissionId);
	}

	private Bill findEditableBill(Long billId) {
		Bill bill = billRepository.findByIdAndDeletedFalse(billId)
				.orElseThrow(() -> new IllegalArgumentException("Bill not found: " + billId));
		if (!"DRAFT".equals(bill.getBillStatus())) {
			throw new IllegalStateException("Only DRAFT bill is editable");
		}
		return bill;
	}

	private void recalculateBill(Bill bill) {
		List<BillLine> lines = billLineRepository.findByBillIdAndDeletedFalseAndLineStatusOrderByIdAsc(
				bill.getId(),
				"ACTIVE");
		BigDecimal gross = sum(lines, BillLine::getGrossAmount);
		BigDecimal discount = sum(lines, BillLine::getDiscountAmount);
		BigDecimal taxable = sum(lines, BillLine::getTaxableAmount);
		BigDecimal tax = sum(lines, BillLine::getTaxAmount);
		BigDecimal net = sum(lines, BillLine::getNetAmount);
		bill.recalculate(gross, discount, taxable, tax, net);
	}

	private BigDecimal sum(List<BillLine> lines, java.util.function.Function<BillLine, BigDecimal> mapper) {
		return lines.stream().map(mapper).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private BigDecimal defaultAmount(BigDecimal value, BigDecimal fallback) {
		return value == null ? fallback : value;
	}

	private PatientView validatePatient(Long patientId) {
		PatientView patient = patientPublicApi.findById(patientId)
				.orElseThrow(() -> new IllegalArgumentException("Patient/UHID not found"));
		if ("MERGED".equals(patient.patientStatus()) || "BLOCKED".equals(patient.patientStatus())) {
			throw new IllegalStateException("This UHID cannot be used for billing");
		}
		return patient;
	}

	private String draftNumber(String prefix) {
		return prefix + "-DRAFT-" + UUID.randomUUID();
	}
}
