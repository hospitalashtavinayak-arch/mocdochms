package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Entity
@Table(name = "vital")
public class Vital {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long opdVisitId;
	private Long patientId;
	private BigDecimal heightCm;
	private BigDecimal weightKg;
	private BigDecimal bmi;
	private BigDecimal temperatureC;
	private Integer pulsePerMin;
	private Integer respiratoryRate;
	private Integer systolicBp;
	private Integer diastolicBp;
	private BigDecimal spo2Percent;
	private BigDecimal bloodSugarRandom;
	private Integer painScore;
	private Instant recordedAt = Instant.now();
	private Long recordedBy;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setHeightCm(BigDecimal heightCm) { this.heightCm = heightCm; recalculateBmi(); }
	public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; recalculateBmi(); }
	public void setTemperatureC(BigDecimal temperatureC) { this.temperatureC = temperatureC; }
	public void setPulsePerMin(Integer pulsePerMin) { this.pulsePerMin = pulsePerMin; }
	public void setRespiratoryRate(Integer respiratoryRate) { this.respiratoryRate = respiratoryRate; }
	public void setSystolicBp(Integer systolicBp) { this.systolicBp = systolicBp; }
	public void setDiastolicBp(Integer diastolicBp) { this.diastolicBp = diastolicBp; }
	public void setSpo2Percent(BigDecimal spo2Percent) { this.spo2Percent = spo2Percent; }
	public void setBloodSugarRandom(BigDecimal bloodSugarRandom) { this.bloodSugarRandom = bloodSugarRandom; }
	public void setPainScore(Integer painScore) { this.painScore = painScore; }
	public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt == null ? Instant.now() : recordedAt; }
	public void setRecordedBy(Long recordedBy) { this.recordedBy = recordedBy; this.createdBy = recordedBy; }
	private void recalculateBmi() {
		if (heightCm == null || weightKg == null || heightCm.compareTo(BigDecimal.ZERO) <= 0) {
			return;
		}
		BigDecimal meters = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
		this.bmi = weightKg.divide(meters.multiply(meters), 2, RoundingMode.HALF_UP);
	}
}
