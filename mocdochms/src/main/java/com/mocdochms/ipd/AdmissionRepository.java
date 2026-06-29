package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
	Optional<Admission> findByIdAndDeletedFalse(Long id);
}
