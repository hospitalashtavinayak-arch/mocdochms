package com.mocdochms.patient;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {
	Optional<Patient> findByBranchIdAndPatientNoAndDeletedFalse(Long branchId, String patientNo);
	Optional<Patient> findByIdAndDeletedFalse(Long id);
	List<Patient> findTop25ByBranchIdAndDisplayNameContainingIgnoreCaseAndDeletedFalseOrderByDisplayNameAsc(Long branchId, String displayName);

	@Query("""
			select patient
			from Patient patient
			where patient.branchId = :branchId
			  and lower(patient.displayName) = lower(:displayName)
			  and patient.gender = :gender
			  and (:ageYears is null or patient.ageYears = :ageYears)
			  and patient.deleted = false
			  and patient.patientStatus = 'ACTIVE'
			""")
	List<Patient> findLikelyDuplicates(
			@Param("branchId") Long branchId,
			@Param("displayName") String displayName,
			@Param("gender") String gender,
			@Param("ageYears") Integer ageYears);
}
