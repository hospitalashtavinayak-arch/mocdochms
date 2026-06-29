package com.mocdochms.numberseries;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NumberSeriesCounterRepository extends JpaRepository<NumberSeriesCounter, Long> {

	@Query(value = """
			with ensured as (
			    insert into number_series_counters
			    (
			        organization_id, number_series_id, financial_year_id, facility_id,
			        branch_id, department_id, cash_counter_id, store_id, scope_key,
			        current_value, version, created_at, updated_at
			    )
			    values
			    (
			        :organizationId, :seriesId, :financialYearId, :facilityId,
			        :branchId, :departmentId, :cashCounterId, :storeId, :scopeKey,
			        :initialValue, 0, current_timestamp, current_timestamp
			    )
			    on conflict (number_series_id, scope_key) do nothing
			),
			bumped as (
			    update number_series_counters
			    set current_value = current_value + :incrementBy,
			        version = version + 1,
			        updated_at = current_timestamp
			    where number_series_id = :seriesId
			      and scope_key = :scopeKey
			    returning id as counter_id, current_value
			)
			select counter_id as counterId, current_value as currentValue
			from bumped
			""", nativeQuery = true)
	CounterIncrementProjection ensureAndIncrement(
			@Param("organizationId") Long organizationId,
			@Param("seriesId") Long seriesId,
			@Param("financialYearId") Long financialYearId,
			@Param("facilityId") Long facilityId,
			@Param("branchId") Long branchId,
			@Param("departmentId") Long departmentId,
			@Param("cashCounterId") Long cashCounterId,
			@Param("storeId") Long storeId,
			@Param("scopeKey") String scopeKey,
			@Param("initialValue") long initialValue,
			@Param("incrementBy") int incrementBy);
}
