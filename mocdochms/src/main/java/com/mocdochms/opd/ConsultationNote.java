package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "consultation_note")
public class ConsultationNote {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long opdVisitId;
	private Long patientId;
	private Long doctorId;
	@Lob private String chiefComplaint;
	@Lob private String historyOfPresentIllness;
	@Lob private String pastHistory;
	@Lob private String familyHistory;
	@Lob private String personalHistory;
	@Lob private String examinationFindings;
	@Lob private String provisionalDiagnosis;
	@Lob private String finalDiagnosis;
	@Lob private String treatmentPlan;
	@Lob private String doctorAdvice;
	private boolean followUpRequired;
	private Integer followUpAfterDays;
	private LocalDate followUpDate;
	private String noteStatus = "DRAFT";
	private Instant signedAt;
	private Long signedBy;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public Long getId() { return id; }
	public Long getOpdVisitId() { return opdVisitId; }
	public Long getPatientId() { return patientId; }
	public Long getDoctorId() { return doctorId; }
	public String getNoteStatus() { return noteStatus; }
	public String getFinalDiagnosis() { return finalDiagnosis; }
	public void ensureEditable() { if ("SIGNED".equals(noteStatus)) throw new IllegalStateException("SIGNED consultation note is not directly editable"); }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
	public void setHistoryOfPresentIllness(String historyOfPresentIllness) { this.historyOfPresentIllness = historyOfPresentIllness; }
	public void setPastHistory(String pastHistory) { this.pastHistory = pastHistory; }
	public void setFamilyHistory(String familyHistory) { this.familyHistory = familyHistory; }
	public void setPersonalHistory(String personalHistory) { this.personalHistory = personalHistory; }
	public void setExaminationFindings(String examinationFindings) { this.examinationFindings = examinationFindings; }
	public void setProvisionalDiagnosis(String provisionalDiagnosis) { this.provisionalDiagnosis = provisionalDiagnosis; }
	public void setFinalDiagnosis(String finalDiagnosis) { this.finalDiagnosis = finalDiagnosis; }
	public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }
	public void setDoctorAdvice(String doctorAdvice) { this.doctorAdvice = doctorAdvice; }
	public void setFollowUpRequired(boolean followUpRequired) { this.followUpRequired = followUpRequired; }
	public void setFollowUpAfterDays(Integer followUpAfterDays) { this.followUpAfterDays = followUpAfterDays; }
	public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
	public void touch(Long userId) { this.updatedAt = Instant.now(); this.updatedBy = userId; }
	public void sign(Long userId) { this.noteStatus = "SIGNED"; this.signedAt = Instant.now(); this.signedBy = userId; touch(userId); }
}
