package com.mocdochms.master;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VisitPolicyRepository extends JpaRepository<VisitPolicy, Long> {

	@Query("""
			select policy
			from VisitPolicy policy
			where policy.branchId = :branchId
			  and policy.visitCategoryId = :visitCategoryId
			  and (policy.patientCategoryId is null or policy.patientCategoryId = :patientCategoryId)
			  and policy.active = true
			  and policy.deleted = false
			order by case when policy.patientCategoryId = :patientCategoryId then 0 else 1 end
			""")
	List<VisitPolicy> resolveVisitPolicyCandidates(
			@Param("branchId") Long branchId,
			@Param("visitCategoryId") Long visitCategoryId,
			@Param("patientCategoryId") Long patientCategoryId);
}
