package com.mocdochms.numberseries;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NumberGenerationRequest(
		@NotNull Long organizationId,
		@NotBlank String documentType,
		@NotBlank String referenceModule,
		@NotBlank String referenceTable,
		@NotNull Long referenceId,
		Long facilityId,
		Long branchId,
		Long departmentId,
		Long cashCounterId,
		Long storeId,
		Long generatedBy,
		String ipAddress,
		String userAgent) {
}
