package com.mocdochms.numberseries;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class SystemServerDateProvider implements ServerDateProvider {

	private final Clock clock;

	public SystemServerDateProvider() {
		this(Clock.systemDefaultZone());
	}

	SystemServerDateProvider(Clock clock) {
		this.clock = clock;
	}

	@Override
	public LocalDate today() {
		return LocalDate.now(clock);
	}
}
