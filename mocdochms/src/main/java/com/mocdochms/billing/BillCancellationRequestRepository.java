package com.mocdochms.billing;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillCancellationRequestRepository extends JpaRepository<BillCancellationRequest, Long> {
}
