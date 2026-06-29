package com.mocdochms.billing;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BillRepository extends JpaRepository<Bill, Long> {

	Optional<Bill> findByIdAndDeletedFalse(Long id);

	@Query("""
			select coalesce(sum(bill.dueAmount), 0)
			from Bill bill
			where bill.patientId = :patientId
			  and bill.deleted = false
			  and bill.billStatus = 'FINALIZED'
			""")
	BigDecimal sumPatientOutstanding(@Param("patientId") Long patientId);

	@Query("""
			select coalesce(sum(bill.dueAmount), 0)
			from Bill bill
			where bill.ipdAdmissionId = :admissionId
			  and bill.deleted = false
			  and bill.billStatus = 'FINALIZED'
			""")
	BigDecimal sumIpdOutstanding(@Param("admissionId") Long admissionId);
}
