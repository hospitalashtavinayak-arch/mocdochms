package com.mocdochms.master;

public record PrintTemplateView(
		Long id,
		Long branchId,
		String code,
		String name,
		String templateType,
		String paperSize,
		String orientation,
		boolean headerEnabled,
		boolean footerEnabled,
		String templateBody,
		boolean defaultTemplate,
		boolean active) {

	static PrintTemplateView from(PrintTemplate template) {
		return new PrintTemplateView(
				template.getId(),
				template.getBranchId(),
				template.getTemplateCode(),
				template.getTemplateName(),
				template.getTemplateType(),
				template.getPaperSize(),
				template.getOrientation(),
				template.isHeaderEnabled(),
				template.isFooterEnabled(),
				template.getTemplateBody(),
				template.isDefaultTemplate(),
				template.isActive());
	}
}
