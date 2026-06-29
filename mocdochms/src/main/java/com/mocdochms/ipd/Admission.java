package com.mocdochms.ipd;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "ipd_admission")
public class Admission {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	@Column(nullable = false)
	Long branchId;
	Long financialYearId;
	@Column(nullable = false, length = 50)
	String ipdNo;
	@Column(nullable = false)
	Long patientId;
	Long patientCategoryId;
	String billingMode = "CASH";
	Long corporateId;
	Long corporateAgreementId;
	LocalDate admissionDate = LocalDate.now();
	LocalTime admissionTime = LocalTime.now();
	String admissionType = "PLANNED";
	String admissionSource = "OPD";
	@Column(nullable = false)
	Long departmentId;
	@Column(nullable = false)
	Long admittingDoctorId;
	Long treatingDoctorId;
	Long referralSourceId;
	String provisionalDiagnosis;
	String chiefComplaint;
	boolean medicoLegalFlag;
	boolean emergencyFlag;
	Long currentWardId;
	Long currentRoomId;
	Long currentBedId;
	String admissionStatus = "ADMITTED";
	String billingStatus = "OPEN";
	LocalDate dischargeDate;
	LocalTime dischargeTime;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;

	static Admission create(AdmitPatientCommand command, String ipdNo) {
		Admission admission = new Admission();
		admission.branchId = command.branchId();
		admission.financialYearId = command.financialYearId();
		admission.ipdNo = ipdNo;
		admission.patientId = command.patientId();
		admission.patientCategoryId = command.patientCategoryId();
		admission.billingMode = command.billingMode() == null ? "CASH" : command.billingMode();
		admission.corporateId = command.corporateId();
		admission.corporateAgreementId = command.corporateAgreementId();
		admission.admissionType = command.admissionType() == null ? "PLANNED" : command.admissionType();
		admission.admissionSource = command.admissionSource() == null ? "OPD" : command.admissionSource();
		admission.departmentId = command.departmentId();
		admission.admittingDoctorId = command.admittingDoctorId();
		admission.treatingDoctorId = command.treatingDoctorId();
		admission.referralSourceId = command.referralSourceId();
		admission.provisionalDiagnosis = command.provisionalDiagnosis();
		admission.chiefComplaint = command.chiefComplaint();
		admission.emergencyFlag = Boolean.TRUE.equals(command.emergencyFlag());
		admission.medicoLegalFlag = Boolean.TRUE.equals(command.medicoLegalFlag());
		admission.createdBy = command.createdBy();
		return admission;
	}

	void attachBed(Long wardId, Long roomId, Long bedId) {
		currentWardId = wardId;
		currentRoomId = roomId;
		currentBedId = bedId;
		admissionStatus = "BED_ALLOCATED";
		touch(null);
	}

	void markUnderTreatment() {
		admissionStatus = "UNDER_TREATMENT";
		touch(null);
	}

	void markDischargeRequested() {
		admissionStatus = "DISCHARGE_REQUESTED";
		billingStatus = "FINAL_BILL_PENDING";
		touch(null);
	}

	void markSummaryPrepared() {
		admissionStatus = "DISCHARGE_SUMMARY_PREPARED";
		touch(null);
	}

	void markInterimBillGenerated() {
		billingStatus = "INTERIM_BILL_GENERATED";
		touch(null);
	}

	void markFinalBillGenerated() {
		admissionStatus = "BILLING_CLEARANCE_PENDING";
		billingStatus = "FINAL_BILL_GENERATED";
		touch(null);
	}

	void markDischarged(Long userId) {
		admissionStatus = "DISCHARGED";
		billingStatus = "CLOSED";
		dischargeDate = LocalDate.now();
		dischargeTime = LocalTime.now();
		touch(userId);
	}

	private void touch(Long userId) {
		updatedAt = Instant.now();
		updatedBy = userId;
	}
}
