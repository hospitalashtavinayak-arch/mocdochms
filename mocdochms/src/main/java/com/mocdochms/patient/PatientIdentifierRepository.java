package com.mocdochms.patient;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientIdentifierRepository extends JpaRepository<PatientIdentifier, Long> {
	List<PatientIdentifier> findByBranchIdAndIdentifierTypeAndIdentifierValueAndDeletedFalse(
			Long branchId,
			String identifierType,
			String identifierValue);
}
