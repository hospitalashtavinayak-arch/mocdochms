package com.mocdochms.numberseries;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "number_series_counters")
public class NumberSeriesCounter {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long organizationId;
	private Long numberSeriesId;
	private Long financialYearId;
	private Long facilityId;
	private Long branchId;
	private Long departmentId;
	private Long cashCounterId;
	private Long storeId;
	private String scopeKey;
	private long currentValue;
	private long version;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() {
		return id;
	}
}
