package com.mocdochms.numberseries;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NumberAllocationRepository extends JpaRepository<NumberAllocation, Long> {

	@Query("""
			select allocation
			from NumberAllocation allocation
			where allocation.organizationId = :organizationId
			  and allocation.documentType = :documentType
			  and allocation.referenceTable = :referenceTable
			  and allocation.referenceId = :referenceId
			""")
	Optional<NumberAllocation> findByReference(
			@Param("organizationId") Long organizationId,
			@Param("documentType") String documentType,
			@Param("referenceTable") String referenceTable,
			@Param("referenceId") Long referenceId);
}
