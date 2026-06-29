package com.mocdochms.billing;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientAdvanceRepository extends JpaRepository<PatientAdvance, Long> {

	@Query("""
			select coalesce(sum(advance.balanceAmount), 0)
			from PatientAdvance advance
			where advance.ipdAdmissionId = :admissionId
			  and advance.deleted = false
			  and advance.advanceStatus = 'ACTIVE'
			""")
	BigDecimal sumIpdAdvanceBalance(@Param("admissionId") Long admissionId);
}
