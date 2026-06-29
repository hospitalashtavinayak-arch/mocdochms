package com.mocdochms.numberseries;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NumberSeriesRepository extends JpaRepository<NumberSeries, Long> {

	Optional<NumberSeries> findByOrganizationIdAndDocumentTypeAndActiveTrue(
			Long organizationId,
			String documentType);
}
