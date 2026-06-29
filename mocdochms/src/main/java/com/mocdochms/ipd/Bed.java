package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_bed")
public class Bed {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long wardId;
	Long roomId;
	String bedCode;
	String bedName;
	String bedType;
	Long serviceId;
	String bedStatus = "AVAILABLE";
	boolean active = true;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;

	void occupy() {
		bedStatus = "OCCUPIED";
		updatedAt = Instant.now();
	}

	void releaseToHousekeeping() {
		bedStatus = "HOUSEKEEPING";
		updatedAt = Instant.now();
	}
}
