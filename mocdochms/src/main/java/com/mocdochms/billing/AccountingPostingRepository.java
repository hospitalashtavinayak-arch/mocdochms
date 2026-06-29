package com.mocdochms.billing;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountingPostingRepository extends JpaRepository<AccountingPosting, Long> {
}
