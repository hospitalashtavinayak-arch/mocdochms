package com.mocdochms.master;

import java.math.BigDecimal;

public record ServiceView(
		Long id,
		Long branchId,
		String code,
		String name,
		Long serviceGroupId,
		String serviceType,
		Long departmentId,
		boolean doctorRequired,
		boolean taxable,
		BigDecimal gstRate,
		boolean billable,
		boolean active) {

	static ServiceView from(ServiceMaster service) {
		return new ServiceView(
				service.getId(),
				service.getBranchId(),
				service.getServiceCode(),
				service.getServiceName(),
				service.getServiceGroupId(),
				service.getServiceType(),
				service.getDepartmentId(),
				service.isDoctorRequired(),
				service.isTaxable(),
				service.getGstRate(),
				service.isBillable(),
				service.isActive());
	}
}
