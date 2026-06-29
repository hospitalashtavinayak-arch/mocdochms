package com.mocdochms.opd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationNoteRepository extends JpaRepository<ConsultationNote, Long> {

	Optional<ConsultationNote> findByOpdVisitIdAndDeletedFalse(Long opdVisitId);
}
