package com.mocdochms.opd;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OpdQueueRepository extends JpaRepository<OpdQueue, Long> {

	Optional<OpdQueue> findByOpdVisitIdAndDeletedFalse(Long opdVisitId);

	Optional<OpdQueue> findByIdAndDeletedFalse(Long id);

	@Query("""
			select coalesce(max(queue.tokenNo), 0)
			from OpdQueue queue
			where queue.branchId = :branchId
			  and queue.doctorId = :doctorId
			  and queue.queueDate = :queueDate
			  and queue.deleted = false
			""")
	int maxTokenForDoctorDate(
			@Param("branchId") Long branchId,
			@Param("doctorId") Long doctorId,
			@Param("queueDate") LocalDate queueDate);
}
