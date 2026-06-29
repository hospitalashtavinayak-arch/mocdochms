package com.mocdochms.numberseries;

import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class FinancialYearCodeResolver {

	public String resolveFyCode(LocalDate serverDate) {
		int year = serverDate.getYear();
		int month = serverDate.getMonthValue();
		int startYear;
		int endYear;

		if (month >= 4) {
			startYear = year;
			endYear = year + 1;
		}
		else {
			startYear = year - 1;
			endYear = year;
		}

		return String.format("%02d%02d", startYear % 100, endYear % 100);
	}
}
