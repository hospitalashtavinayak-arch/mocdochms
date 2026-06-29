package com.mocdochms.numberseries;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinancialYearRepository extends JpaRepository<FinancialYear, Long> {

	@Query("""
			select fy
			from FinancialYear fy
			where fy.organizationId = :organizationId
			  and fy.status = 'OPEN'
			  and fy.active = true
			  and :serverDate between fy.startDate and fy.endDate
			""")
	Optional<FinancialYear> findOpenFinancialYearByServerDate(
			@Param("organizationId") Long organizationId,
			@Param("serverDate") LocalDate serverDate);
}
