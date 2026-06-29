package com.mocdochms.opd;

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
@Table(name = "appointment")
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String appointmentNo;
	private Long patientId;
	private Long patientCategoryId;
	private Long departmentId;
	private Long doctorId;
	private LocalDate appointmentDate;
	private LocalTime startTime;
	private LocalTime endTime;
	private String appointmentType = "OPD";
	private String appointmentSource = "FRONT_DESK";
	private String appointmentStatus = "SCHEDULED";
	private String reason;
	private String remarks;
	private Long convertedOpdVisitId;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public Long getFinancialYearId() { return financialYearId; }
	public String getAppointmentNo() { return appointmentNo; }
	public Long getPatientId() { return patientId; }
	public Long getPatientCategoryId() { return patientCategoryId; }
	public Long getDepartmentId() { return departmentId; }
	public Long getDoctorId() { return doctorId; }
	public LocalDate getAppointmentDate() { return appointmentDate; }
	public LocalTime getStartTime() { return startTime; }
	public LocalTime getEndTime() { return endTime; }
	public String getAppointmentStatus() { return appointmentStatus; }
	public boolean isDeleted() { return deleted; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setAppointmentNo(String appointmentNo) { this.appointmentNo = appointmentNo; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setPatientCategoryId(Long patientCategoryId) { this.patientCategoryId = patientCategoryId; }
	public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
	public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
	public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
	public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType == null ? "OPD" : appointmentType; }
	public void setAppointmentSource(String appointmentSource) { this.appointmentSource = appointmentSource == null ? "FRONT_DESK" : appointmentSource; }
	public void setReason(String reason) { this.reason = reason; }
	public void setRemarks(String remarks) { this.remarks = remarks; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
	public void markConverted(Long opdVisitId) {
		this.convertedOpdVisitId = opdVisitId;
		this.appointmentStatus = "CONVERTED_TO_OPD";
		this.updatedAt = Instant.now();
	}
}
