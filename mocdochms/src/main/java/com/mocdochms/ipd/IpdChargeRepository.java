package com.mocdochms.ipd;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IpdChargeRepository extends JpaRepository<IpdCharge, Long> {
	List<IpdCharge> findByAdmissionIdAndChargeStatusAndDeletedFalseOrderByChargeDateAscChargeTimeAsc(Long admissionId, String chargeStatus);
	boolean existsByAdmissionIdAndSourceModuleAndSourceEntityIdAndChargeDateAndChargeStatusNotAndDeletedFalse(
			Long admissionId, String sourceModule, Long sourceEntityId, LocalDate chargeDate, String chargeStatus);

	@Query("""
			select coalesce(sum(charge.netAmount), 0)
			from IpdCharge charge
			where charge.admissionId = :admissionId
			  and charge.deleted = false
			  and charge.chargeStatus <> 'CANCELLED'
			""")
	BigDecimal sumCharges(@Param("admissionId") Long admissionId);

	@Query("""
			select coalesce(sum(charge.netAmount), 0)
			from IpdCharge charge
			where charge.admissionId = :admissionId
			  and charge.deleted = false
			  and charge.chargeStatus = 'UNBILLED'
			""")
	BigDecimal sumUnbilledCharges(@Param("admissionId") Long admissionId);
}
