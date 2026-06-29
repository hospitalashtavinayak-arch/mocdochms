package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "diagnosis")
public class Diagnosis {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long opdVisitId;
	private Long patientId;
	private Long doctorId;
	private String diagnosisType = "PROVISIONAL";
	private String diagnosisText;
	private String icdCode;
	private boolean primaryDiagnosis;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setDiagnosisType(String diagnosisType) { this.diagnosisType = diagnosisType == null ? "PROVISIONAL" : diagnosisType; }
	public void setDiagnosisText(String diagnosisText) { this.diagnosisText = diagnosisText; }
	public void setIcdCode(String icdCode) { this.icdCode = icdCode; }
	public void setPrimaryDiagnosis(boolean primaryDiagnosis) { this.primaryDiagnosis = primaryDiagnosis; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
