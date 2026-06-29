package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patient_contact")
public class PatientContact {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long patientId;
	private String mobile;
	private String alternateMobile;
	private String email;
	private String addressLine1;
	private String addressLine2;
	private String village;
	private String city;
	private String district;
	private String state;
	@Column(nullable = false)
	private String country = "India";
	private String pincode;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@Version
	private long version;
	public String getMobile() { return mobile; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setMobile(String mobile) { this.mobile = mobile; }
	public void setAlternateMobile(String alternateMobile) { this.alternateMobile = alternateMobile; }
	public void setEmail(String email) { this.email = email; }
	public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
	public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
	public void setCity(String city) { this.city = city; }
	public void setDistrict(String district) { this.district = district; }
	public void setState(String state) { this.state = state; }
	public void setPincode(String pincode) { this.pincode = pincode; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
