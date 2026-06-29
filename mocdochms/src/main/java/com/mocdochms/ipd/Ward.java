package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_ward")
public class Ward {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	String wardCode;
	String wardName;
	String wardType;
	Long departmentId;
	String genderRestriction = "ANY";
	boolean active = true;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;
}
