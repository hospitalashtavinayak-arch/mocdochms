package com.mocdochms.master;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public record MasterDefinition(
		String slug,
		String title,
		String menuGroup,
		Class<?> entityClass,
		JpaRepository<?, Long> repository,
		String codeField,
		String nameField,
		List<MasterField> fields,
		List<String> gridFields) {
}
