package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "corporate_agreement", schema = "master")
public class CorporateAgreement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long corporateId;

	@Column(nullable = false, length = 60)
	private String agreementNo;

	private String agreementName;

	@Column(nullable = false)
	private LocalDate validFrom;

	private LocalDate validTo;

	@Column(nullable = false, length = 40)
	private String billingMode = "CREDIT";

	@Column(nullable = false)
	private boolean claimRequired;

	@Column(nullable = false)
	private boolean preauthRequired;

	private Long tariffPlanId;

	@Column(nullable = false)
	private boolean active = true;

	private Instant createdAt;
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;
}
