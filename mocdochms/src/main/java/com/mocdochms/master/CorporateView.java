package com.mocdochms.master;

import java.math.BigDecimal;

public record CorporateView(
		Long id,
		Long branchId,
		String code,
		String name,
		String type,
		String mobile,
		String gstin,
		boolean creditAllowed,
		BigDecimal creditLimit,
		int creditDays,
		boolean active) {

	static CorporateView from(Corporate corporate) {
		return new CorporateView(
				corporate.getId(),
				corporate.getBranchId(),
				corporate.getCorporateCode(),
				corporate.getCorporateName(),
				corporate.getCorporateType(),
				corporate.getMobile(),
				corporate.getGstin(),
				corporate.isCreditAllowed(),
				corporate.getCreditLimit(),
				corporate.getCreditDays(),
				corporate.isActive());
	}
}
