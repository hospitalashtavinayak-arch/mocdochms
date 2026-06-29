package com.mocdochms.master;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TariffPlanRepository extends JpaRepository<TariffPlan, Long> {

	@Query("""
			select plan
			from TariffPlan plan
			where plan.branchId = :branchId
			  and plan.active = true
			  and plan.deleted = false
			  and (:patientCategoryId is null or plan.patientCategoryId = :patientCategoryId)
			  and (:corporateId is null or plan.corporateId = :corporateId)
			  and plan.validFrom <= :date
			  and (plan.validTo is null or plan.validTo >= :date)
			order by
			  case when plan.corporateId = :corporateId then 0 else 1 end,
			  case when plan.patientCategoryId = :patientCategoryId then 0 else 1 end,
			  plan.validFrom desc
			""")
	List<TariffPlan> resolveTariffPlanCandidates(
			@Param("branchId") Long branchId,
			@Param("patientCategoryId") Long patientCategoryId,
			@Param("corporateId") Long corporateId,
			@Param("date") LocalDate date);
}
