package com.mocdochms.billing;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

	Optional<Receipt> findByIdAndDeletedFalse(Long id);
}
