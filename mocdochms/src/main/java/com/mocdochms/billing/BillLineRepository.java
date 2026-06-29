package com.mocdochms.billing;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillLineRepository extends JpaRepository<BillLine, Long> {

	int countByBillIdAndDeletedFalse(Long billId);

	List<BillLine> findByBillIdAndDeletedFalseAndLineStatusOrderByIdAsc(Long billId, String lineStatus);
}
