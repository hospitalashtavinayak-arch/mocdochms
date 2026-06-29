package com.mocdochms.opd;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationAdviceRepository extends JpaRepository<InvestigationAdvice, Long> {

	List<InvestigationAdvice> findByOpdVisitIdAndDeletedFalse(Long opdVisitId);
}
