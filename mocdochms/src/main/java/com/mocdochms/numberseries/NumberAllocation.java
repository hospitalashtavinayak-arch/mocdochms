package com.mocdochms.numberseries;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "number_allocations")
public class NumberAllocation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long organizationId;

	@Column(nullable = false)
	private Long numberSeriesId;

	@Column(nullable = false)
	private Long counterId;

	private Long financialYearId;

	@Column(nullable = false, length = 50)
	private String moduleCode;

	@Column(nullable = false, length = 80)
	private String documentType;

	@Column(nullable = false, length = 30)
	private String prefix;

	@Column(length = 10)
	private String fyCode;

	@Column(nullable = false)
	private long sequenceValue;

	@Column(nullable = false, length = 150)
	private String generatedNumber;

	@Column(nullable = false, length = 50)
	private String referenceModule;

	@Column(nullable = false, length = 100)
	private String referenceTable;

	@Column(nullable = false)
	private Long referenceId;

	@Column(nullable = false, length = 30)
	private String allocationStatus = "ASSIGNED";

	@Column(length = 120)
	private String idempotencyKey;

	private Long generatedBy;
	private Instant generatedAt = Instant.now();
	private Long cancelledBy;
	private Instant cancelledAt;
	private String cancelReason;
	private String ipAddress;
	private String userAgent;

	public String getGeneratedNumber() { return generatedNumber; }
	public long getSequenceValue() { return sequenceValue; }
	public String getPrefix() { return prefix; }
	public String getFyCode() { return fyCode; }
	public String getDocumentType() { return documentType; }

	public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }
	public void setNumberSeriesId(Long numberSeriesId) { this.numberSeriesId = numberSeriesId; }
	public void setCounterId(Long counterId) { this.counterId = counterId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
	public void setDocumentType(String documentType) { this.documentType = documentType; }
	public void setPrefix(String prefix) { this.prefix = prefix; }
	public void setFyCode(String fyCode) { this.fyCode = fyCode; }
	public void setSequenceValue(long sequenceValue) { this.sequenceValue = sequenceValue; }
	public void setGeneratedNumber(String generatedNumber) { this.generatedNumber = generatedNumber; }
	public void setReferenceModule(String referenceModule) { this.referenceModule = referenceModule; }
	public void setReferenceTable(String referenceTable) { this.referenceTable = referenceTable; }
	public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }
	public void setGeneratedBy(Long generatedBy) { this.generatedBy = generatedBy; }
	public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
	public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
}
