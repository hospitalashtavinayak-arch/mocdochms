package com.mocdochms.ipd;

import com.mocdochms.billing.BillView;

public interface IpdPublicApi {

	AdmissionView admitPatient(AdmitPatientCommand command);

	BedAllocationView allocateBed(AllocateBedCommand command);

	BedTransferView transferBed(TransferBedCommand command);

	IpdChargeView addManualCharge(AddIpdChargeCommand command);

	IpdChargeView addDoctorRoundCharge(AddDoctorRoundCommand command);

	void saveNursingNote(SaveNursingNoteCommand command);

	void generateDailyBedCharges(Long admissionId);

	BillView generateInterimBill(Long admissionId);

	DischargeRequestView requestDischarge(RequestDischargeCommand command);

	DischargeSummaryView saveDischargeSummary(SaveDischargeSummaryCommand command);

	BillView generateFinalBill(Long admissionId);

	void markDischarged(Long admissionId);

	AdmissionDashboardView getAdmissionDashboard(Long admissionId);
}
