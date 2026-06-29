package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "investigation_advice_line")
public class InvestigationAdviceLine {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long adviceId;
	private String investigationType;
	private Long serviceId;
	private String serviceCode;
	private String serviceName;
	private String priority = "ROUTINE";
	private String notes;
	private String lineStatus = "ACTIVE";
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public void setAdviceId(Long adviceId) { this.adviceId = adviceId; }
	public void setInvestigationType(String investigationType) { this.investigationType = investigationType; }
	public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
	public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }
	public void setServiceName(String serviceName) { this.serviceName = serviceName; }
	public void setPriority(String priority) { this.priority = priority == null ? "ROUTINE" : priority; }
	public void setNotes(String notes) { this.notes = notes; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
