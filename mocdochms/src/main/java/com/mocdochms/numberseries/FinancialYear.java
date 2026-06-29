package com.mocdochms.numberseries;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "financial_years")
public class FinancialYear {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long organizationId;

	@Column(nullable = false, length = 10)
	private String fyCode;

	@Column(nullable = false, length = 100)
	private String fyName;

	@Column(nullable = false)
	private LocalDate startDate;

	@Column(nullable = false)
	private LocalDate endDate;

	@Column(nullable = false, length = 20)
	private String status = "OPEN";

	@Column(name = "is_active", nullable = false)
	private boolean active = true;

	private Long createdBy;
	private Long updatedBy;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() {
		return id;
	}

	public Long getOrganizationId() {
		return organizationId;
	}

	public String getFyCode() {
		return fyCode;
	}

	public String getFyName() {
		return fyName;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public String getStatus() {
		return status;
	}

	public boolean isActive() {
		return active;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setOrganizationId(Long organizationId) {
		this.organizationId = organizationId;
	}

	public void setFyCode(String fyCode) {
		this.fyCode = fyCode;
	}

	public void setFyName(String fyName) {
		this.fyName = fyName;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
