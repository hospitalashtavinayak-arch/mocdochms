package com.mocdochms.billing;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentAllocationRepository extends JpaRepository<PaymentAllocation, Long> {

	@Query("""
			select coalesce(sum(allocation.allocatedAmount), 0)
			from PaymentAllocation allocation
			where allocation.receiptId = :receiptId
			  and allocation.allocationStatus = 'ACTIVE'
			""")
	BigDecimal sumAllocatedForReceipt(@Param("receiptId") Long receiptId);
}
