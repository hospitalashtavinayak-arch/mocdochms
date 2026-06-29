package com.mocdochms.master;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiscountPolicyRepository extends JpaRepository<DiscountPolicy, Long> {

	@Query("""
			select policy
			from DiscountPolicy policy
			where policy.branchId = :branchId
			  and (policy.patientCategoryId is null or policy.patientCategoryId = :patientCategoryId)
			  and (policy.serviceGroupId is null or policy.serviceGroupId = :serviceGroupId)
			  and (policy.serviceId is null or policy.serviceId = :serviceId)
			  and policy.active = true
			  and policy.deleted = false
			  and policy.validFrom <= :billDate
			  and (policy.validTo is null or policy.validTo >= :billDate)
			order by
			  case when policy.serviceId = :serviceId then 0 else 1 end,
			  case when policy.serviceGroupId = :serviceGroupId then 0 else 1 end,
			  case when policy.patientCategoryId = :patientCategoryId then 0 else 1 end,
			  policy.validFrom desc
			""")
	List<DiscountPolicy> resolveDiscountPolicyCandidates(
			@Param("branchId") Long branchId,
			@Param("patientCategoryId") Long patientCategoryId,
			@Param("serviceGroupId") Long serviceGroupId,
			@Param("serviceId") Long serviceId,
			@Param("billDate") LocalDate billDate);
}
