package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "emergency_contact")
public class EmergencyContact {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long patientId;
	@Column(nullable = false, length = 150)
	private String contactName;
	private String relation;
	@Column(nullable = false, length = 20)
	private String mobile;
	private String alternateMobile;
	private String address;
	@Column(nullable = false)
	private boolean primaryContact = true;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@Version
	private long version;
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setContactName(String contactName) { this.contactName = contactName; }
	public void setRelation(String relation) { this.relation = relation; }
	public void setMobile(String mobile) { this.mobile = mobile; }
	public void setAlternateMobile(String alternateMobile) { this.alternateMobile = alternateMobile; }
	public void setAddress(String address) { this.address = address; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
