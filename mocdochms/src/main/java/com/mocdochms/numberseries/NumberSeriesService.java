package com.mocdochms.numberseries;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NumberSeriesService {

	private final ServerDateProvider serverDateProvider;
	private final FinancialYearCodeResolver financialYearCodeResolver;
	private final FinancialYearRepository financialYearRepository;
	private final NumberSeriesRepository numberSeriesRepository;
	private final NumberAllocationRepository numberAllocationRepository;
	private final NumberSeriesCounterRepository counterRepository;

	public NumberSeriesService(
			ServerDateProvider serverDateProvider,
			FinancialYearCodeResolver financialYearCodeResolver,
			FinancialYearRepository financialYearRepository,
			NumberSeriesRepository numberSeriesRepository,
			NumberAllocationRepository numberAllocationRepository,
			NumberSeriesCounterRepository counterRepository) {
		this.serverDateProvider = serverDateProvider;
		this.financialYearCodeResolver = financialYearCodeResolver;
		this.financialYearRepository = financialYearRepository;
		this.numberSeriesRepository = numberSeriesRepository;
		this.numberAllocationRepository = numberAllocationRepository;
		this.counterRepository = counterRepository;
	}

	@Transactional
	public NumberGenerationResponse assignFinalNumber(NumberGenerationRequest request) {
		LocalDate serverDate = serverDateProvider.today();
		String expectedFyCode = financialYearCodeResolver.resolveFyCode(serverDate);

		FinancialYear fy = financialYearRepository
				.findOpenFinancialYearByServerDate(request.organizationId(), serverDate)
				.orElseThrow(() -> new IllegalStateException(
						"Open financial year not found for server date " + serverDate));

		if (!fy.getFyCode().equals(expectedFyCode)) {
			throw new IllegalStateException(
					"Financial year mismatch. Server date=" + serverDate
							+ ", expected FY=" + expectedFyCode
							+ ", database FY=" + fy.getFyCode());
		}

		NumberSeries series = numberSeriesRepository
				.findByOrganizationIdAndDocumentTypeAndActiveTrue(
						request.organizationId(),
						request.documentType())
				.orElseThrow(() -> new IllegalStateException(
						"Number series not configured for " + request.documentType()));

		if (series.isExternalReference()) {
			throw new IllegalStateException(
					"External reference document type cannot generate internal numbers: "
							+ request.documentType());
		}

		Optional<NumberAllocation> existing = numberAllocationRepository.findByReference(
				request.organizationId(),
				request.documentType(),
				request.referenceTable(),
				request.referenceId());

		if (existing.isPresent()) {
			return toResponse(existing.get());
		}

		String scopeKey = buildScopeKey(request, series, fy);
		long initialValue = series.getStartValue() - series.getIncrementBy();

		CounterIncrementProjection counter = counterRepository.ensureAndIncrement(
				request.organizationId(),
				series.getId(),
				fy.getId(),
				request.facilityId(),
				request.branchId(),
				request.departmentId(),
				request.cashCounterId(),
				request.storeId(),
				scopeKey,
				initialValue,
				series.getIncrementBy());

		long sequence = counter.getCurrentValue();
		String generatedNumber = buildNumber(series, fy, sequence);

		NumberAllocation allocation = new NumberAllocation();
		allocation.setOrganizationId(request.organizationId());
		allocation.setNumberSeriesId(series.getId());
		allocation.setCounterId(counter.getCounterId());
		allocation.setFinancialYearId(fy.getId());
		allocation.setModuleCode(series.getModuleCode());
		allocation.setDocumentType(series.getDocumentType());
		allocation.setPrefix(series.getPrefix());
		allocation.setFyCode(fy.getFyCode());
		allocation.setSequenceValue(sequence);
		allocation.setGeneratedNumber(generatedNumber);
		allocation.setReferenceModule(request.referenceModule());
		allocation.setReferenceTable(request.referenceTable());
		allocation.setReferenceId(request.referenceId());
		allocation.setGeneratedBy(request.generatedBy());
		allocation.setIpAddress(request.ipAddress());
		allocation.setUserAgent(request.userAgent());

		return toResponse(numberAllocationRepository.save(allocation));
	}

	String buildScopeKey(NumberGenerationRequest request, NumberSeries series, FinancialYear fy) {
		String base = "ORG:" + request.organizationId();
		String fyPart = "|FY:" + fy.getFyCode();

		return switch (series.getScopePolicy()) {
			case "ORGANIZATION" -> base + fyPart;
			case "FACILITY" -> base + "|FAC:" + requiredScopeValue("facilityId", request.facilityId()) + fyPart;
			case "BRANCH" -> base + "|BR:" + requiredScopeValue("branchId", request.branchId()) + fyPart;
			case "DEPARTMENT" -> base + "|DEPT:" + requiredScopeValue("departmentId", request.departmentId()) + fyPart;
			case "CASH_COUNTER" -> base + "|COUNTER:" + requiredScopeValue("cashCounterId", request.cashCounterId()) + fyPart;
			case "STORE" -> base + "|STORE:" + requiredScopeValue("storeId", request.storeId()) + fyPart;
			default -> throw new IllegalStateException("Invalid scope policy: " + series.getScopePolicy());
		};
	}

	String buildNumber(NumberSeries series, FinancialYear fy, long sequence) {
		String seq = String.valueOf(sequence);

		if (series.isPaddingEnabled()) {
			seq = String.format("%0" + series.getPaddingLength() + "d", sequence);
		}

		return series.getPattern()
				.replace("{PREFIX}", series.getPrefix())
				.replace("{FY}", fy.getFyCode())
				.replace("{SEQ}", seq);
	}

	private Long requiredScopeValue(String fieldName, Long value) {
		if (value == null) {
			throw new IllegalArgumentException(fieldName + " is required for scoped number series");
		}
		return value;
	}

	private NumberGenerationResponse toResponse(NumberAllocation allocation) {
		return new NumberGenerationResponse(
				allocation.getGeneratedNumber(),
				allocation.getSequenceValue(),
				allocation.getPrefix(),
				allocation.getFyCode(),
				allocation.getDocumentType());
	}
}
