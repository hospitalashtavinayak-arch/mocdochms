package com.mocdochms.numberseries;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FinancialYearCodeResolverTests {

	private final FinancialYearCodeResolver resolver = new FinancialYearCodeResolver();

	@Test
	void resolvesAprilToMarchFinancialYear() {
		assertThat(resolver.resolveFyCode(LocalDate.of(2026, 4, 1))).isEqualTo("2627");
		assertThat(resolver.resolveFyCode(LocalDate.of(2026, 12, 31))).isEqualTo("2627");
		assertThat(resolver.resolveFyCode(LocalDate.of(2027, 1, 1))).isEqualTo("2627");
		assertThat(resolver.resolveFyCode(LocalDate.of(2027, 3, 31))).isEqualTo("2627");
		assertThat(resolver.resolveFyCode(LocalDate.of(2027, 4, 1))).isEqualTo("2728");
	}
}
