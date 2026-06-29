package com.mocdochms.master;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrintTemplateRepository extends JpaRepository<PrintTemplate, Long> {

	Optional<PrintTemplate> findFirstByBranchIdAndTemplateTypeAndDefaultTemplateTrueAndActiveTrueAndDeletedFalse(
			Long branchId,
			String templateType);
}
