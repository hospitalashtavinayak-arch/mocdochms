package com.mocdochms.patient;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "patient")
public class Patient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String patientNo;
	private String title;
	@Column(nullable = false, length = 100)
	private String firstName;
	private String middleName;
	private String lastName;
	@Column(nullable = false, length = 250)
	private String displayName;
	@Column(nullable = false, length = 20)
	private String gender;
	private LocalDate dateOfBirth;
	private Integer ageYears;
	private Integer ageMonths;
	private Integer ageDays;
	private String ageText;
	private String bloodGroup;
	private String maritalStatus;
	private String occupation;
	private Long currentPatientCategoryId;
	private Long currentCorporateId;
	@Column(nullable = false)
	private boolean vipFlag;
	@Column(nullable = false)
	private boolean medicoLegalFlag;
	@Column(nullable = false)
	private boolean unknownPatientFlag;
	@Column(nullable = false, length = 40)
	private String registrationSource = "FRONT_DESK";
	@Column(nullable = false, length = 40)
	private String patientStatus = "ACTIVE";
	private Long mergedIntoPatientId;
	private Instant mergedAt;
	private Long mergedBy;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;

	public void markMerged(Long survivorPatientId, Long userId) {
		this.patientStatus = "MERGED";
		this.mergedIntoPatientId = survivorPatientId;
		this.mergedBy = userId;
		this.mergedAt = Instant.now();
	}

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getPatientNo() { return patientNo; }
	public String getDisplayName() { return displayName; }
	public String getGender() { return gender; }
	public LocalDate getDateOfBirth() { return dateOfBirth; }
	public Integer getAgeYears() { return ageYears; }
	public Long getCurrentPatientCategoryId() { return currentPatientCategoryId; }
	public Long getCurrentCorporateId() { return currentCorporateId; }
	public String getPatientStatus() { return patientStatus; }

	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setPatientNo(String patientNo) { this.patientNo = patientNo; }
	public void setTitle(String title) { this.title = title; }
	public void setFirstName(String firstName) { this.firstName = firstName; }
	public void setMiddleName(String middleName) { this.middleName = middleName; }
	public void setLastName(String lastName) { this.lastName = lastName; }
	public void setDisplayName(String displayName) { this.displayName = displayName; }
	public void setGender(String gender) { this.gender = gender; }
	public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
	public void setAgeYears(Integer ageYears) { this.ageYears = ageYears; }
	public void setAgeMonths(Integer ageMonths) { this.ageMonths = ageMonths; }
	public void setAgeDays(Integer ageDays) { this.ageDays = ageDays; }
	public void setAgeText(String ageText) { this.ageText = ageText; }
	public void setCurrentPatientCategoryId(Long currentPatientCategoryId) { this.currentPatientCategoryId = currentPatientCategoryId; }
	public void setCurrentCorporateId(Long currentCorporateId) { this.currentCorporateId = currentCorporateId; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
