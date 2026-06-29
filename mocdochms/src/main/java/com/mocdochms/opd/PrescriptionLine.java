package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "prescription_line")
public class PrescriptionLine {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long prescriptionId;
	private Long itemId;
	private String medicineName;
	private String medicineType;
	private String strength;
	private String dosage;
	private String frequency;
	private String route;
	private Integer durationDays;
	private BigDecimal quantity;
	private String beforeAfterFood;
	private String instruction;
	private int sortOrder = 1;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }
	public void setItemId(Long itemId) { this.itemId = itemId; }
	public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
	public void setMedicineType(String medicineType) { this.medicineType = medicineType; }
	public void setStrength(String strength) { this.strength = strength; }
	public void setDosage(String dosage) { this.dosage = dosage; }
	public void setFrequency(String frequency) { this.frequency = frequency; }
	public void setRoute(String route) { this.route = route; }
	public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
	public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
	public void setBeforeAfterFood(String beforeAfterFood) { this.beforeAfterFood = beforeAfterFood; }
	public void setInstruction(String instruction) { this.instruction = instruction; }
	public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
