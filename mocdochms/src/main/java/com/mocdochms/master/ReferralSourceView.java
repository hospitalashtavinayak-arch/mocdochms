package com.mocdochms.master;

public record ReferralSourceView(
		Long id,
		Long branchId,
		String code,
		String name,
		String type,
		String mobile,
		boolean commissionApplicable,
		boolean tdsApplicable,
		boolean active) {

	static ReferralSourceView from(ReferralSource referralSource) {
		return new ReferralSourceView(
				referralSource.getId(),
				referralSource.getBranchId(),
				referralSource.getReferralCode(),
				referralSource.getReferralName(),
				referralSource.getReferralType(),
				referralSource.getMobile(),
				referralSource.isCommissionApplicable(),
				referralSource.isTdsApplicable(),
				referralSource.isActive());
	}
}
