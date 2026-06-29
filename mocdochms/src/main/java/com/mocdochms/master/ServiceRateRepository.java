package com.mocdochms.master;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRateRepository extends JpaRepository<ServiceRate, Long> {

	@Query("""
			select rate
			from ServiceRate rate
			where rate.branchId = :branchId
			  and rate.tariffPlanId = :tariffPlanId
			  and rate.serviceId = :serviceId
			  and rate.active = true
			  and rate.deleted = false
			  and rate.effectiveFrom <= :serviceDate
			  and (rate.effectiveTo is null or rate.effectiveTo >= :serviceDate)
			order by rate.effectiveFrom desc
			""")
	List<ServiceRate> resolveServiceRateCandidates(
			@Param("branchId") Long branchId,
			@Param("tariffPlanId") Long tariffPlanId,
			@Param("serviceId") Long serviceId,
			@Param("serviceDate") LocalDate serviceDate);
}
