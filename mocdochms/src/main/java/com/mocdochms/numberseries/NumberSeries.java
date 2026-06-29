package com.mocdochms.numberseries;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "number_series")
public class NumberSeries {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long organizationId;

	@Column(nullable = false, length = 50)
	private String moduleCode;

	@Column(nullable = false, length = 80)
	private String documentType;

	@Column(nullable = false, length = 150)
	private String seriesName;

	@Column(nullable = false, length = 30)
	private String prefix;

	@Column(nullable = false, length = 120)
	private String pattern = "{PREFIX}-{FY}/{SEQ}";

	@Column(nullable = false, length = 30)
	private String resetPolicy = "FINANCIAL_YEAR";

	@Column(nullable = false, length = 30)
	private String scopePolicy = "ORGANIZATION";

	@Column(nullable = false)
	private boolean paddingEnabled;

	@Column(nullable = false)
	private int paddingLength = 1;

	@Column(nullable = false)
	private long startValue = 1;

	@Column(nullable = false)
	private int incrementBy = 1;

	@Column(name = "is_legal_document", nullable = false)
	private boolean legalDocument = true;

	@Column(nullable = false, length = 50)
	private String assignOnEvent = "POST";

	@Column(nullable = false)
	private boolean allowManualOverride;

	@Column(nullable = false)
	private boolean allowPrefixChange;

	@Column(name = "is_external_reference", nullable = false)
	private boolean externalReference;

	@Column(name = "is_active", nullable = false)
	private boolean active = true;

	private String description;
	private Long createdBy;
	private Long updatedBy;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() { return id; }
	public Long getOrganizationId() { return organizationId; }
	public String getModuleCode() { return moduleCode; }
	public String getDocumentType() { return documentType; }
	public String getSeriesName() { return seriesName; }
	public String getPrefix() { return prefix; }
	public String getPattern() { return pattern; }
	public String getResetPolicy() { return resetPolicy; }
	public String getScopePolicy() { return scopePolicy; }
	public boolean isPaddingEnabled() { return paddingEnabled; }
	public int getPaddingLength() { return paddingLength; }
	public long getStartValue() { return startValue; }
	public int getIncrementBy() { return incrementBy; }
	public boolean isLegalDocument() { return legalDocument; }
	public String getAssignOnEvent() { return assignOnEvent; }
	public boolean isExternalReference() { return externalReference; }
	public boolean isActive() { return active; }

	public void setId(Long id) { this.id = id; }
	public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }
	public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
	public void setDocumentType(String documentType) { this.documentType = documentType; }
	public void setSeriesName(String seriesName) { this.seriesName = seriesName; }
	public void setPrefix(String prefix) { this.prefix = prefix; }
	public void setPattern(String pattern) { this.pattern = pattern; }
	public void setResetPolicy(String resetPolicy) { this.resetPolicy = resetPolicy; }
	public void setScopePolicy(String scopePolicy) { this.scopePolicy = scopePolicy; }
	public void setPaddingEnabled(boolean paddingEnabled) { this.paddingEnabled = paddingEnabled; }
	public void setPaddingLength(int paddingLength) { this.paddingLength = paddingLength; }
	public void setStartValue(long startValue) { this.startValue = startValue; }
	public void setIncrementBy(int incrementBy) { this.incrementBy = incrementBy; }
	public void setLegalDocument(boolean legalDocument) { this.legalDocument = legalDocument; }
	public void setAssignOnEvent(String assignOnEvent) { this.assignOnEvent = assignOnEvent; }
	public void setActive(boolean active) { this.active = active; }
}
