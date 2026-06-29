package com.mocdochms.numberseries;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NumberSeriesServiceUnitTests {

	private final NumberSeriesService service = new NumberSeriesService(null, null, null, null, null, null);

	@Test
	void buildsOrganizationScopeKeyWithFy() {
		NumberSeries series = new NumberSeries();
		series.setScopePolicy("ORGANIZATION");

		FinancialYear fy = new FinancialYear();
		fy.setFyCode("2627");

		assertThat(service.buildScopeKey(request(), series, fy)).isEqualTo("ORG:1|FY:2627");
	}

	@Test
	void buildsCashCounterScopeKeyWithFy() {
		NumberSeries series = new NumberSeries();
		series.setScopePolicy("CASH_COUNTER");

		FinancialYear fy = new FinancialYear();
		fy.setFyCode("2627");

		assertThat(service.buildScopeKey(request(), series, fy)).isEqualTo("ORG:1|COUNTER:3|FY:2627");
	}

	@Test
	void buildsUnpaddedAndPaddedNumbers() {
		NumberSeries series = new NumberSeries();
		series.setPrefix("UHID");
		series.setPattern("{PREFIX}-{FY}/{SEQ}");

		FinancialYear fy = new FinancialYear();
		fy.setFyCode("2627");

		assertThat(service.buildNumber(series, fy, 1)).isEqualTo("UHID-2627/1");

		series.setPaddingEnabled(true);
		series.setPaddingLength(6);

		assertThat(service.buildNumber(series, fy, 1)).isEqualTo("UHID-2627/000001");
	}

	private NumberGenerationRequest request() {
		return new NumberGenerationRequest(
				1L,
				"RECEIPT",
				"BILLING",
				"receipts",
				10L,
				2L,
				2L,
				4L,
				3L,
				5L,
				99L,
				"127.0.0.1",
				"test");
	}
}
