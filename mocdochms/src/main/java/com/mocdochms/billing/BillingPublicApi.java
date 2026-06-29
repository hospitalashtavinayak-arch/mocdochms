package com.mocdochms.billing;

import java.math.BigDecimal;
import java.util.List;

public interface BillingPublicApi {

	BillView createDraftBill(CreateBillCommand command);

	BillView addBillLine(AddBillLineCommand command);

	BillView finalizeBill(Long billId);

	ReceiptView receivePayment(ReceivePaymentCommand command);

	ReceiptView receiveIpdAdvance(ReceiveIpdAdvanceCommand command);

	void allocatePayment(Long receiptId, List<PaymentAllocationCommand> allocations);

	Long requestDiscount(DiscountRequestCommand command);

	Long requestRefund(RefundRequestCommand command);

	Long requestBillCancellation(BillCancellationCommand command);

	PatientOutstandingView getPatientOutstanding(Long patientId);

	BigDecimal getIpdCurrentOutstanding(Long admissionId);

	BigDecimal getIpdAdvanceBalance(Long admissionId);
}
