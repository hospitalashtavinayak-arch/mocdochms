package com.mocdochms.master;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class MasterAdminService {

	private final Map<String, MasterDefinition> definitions;

	public MasterAdminService(
			DepartmentRepository departmentRepository,
			UnitRepository unitRepository,
			DesignationRepository designationRepository,
			DoctorRepository doctorRepository,
			PatientCategoryRepository patientCategoryRepository,
			VisitCategoryRepository visitCategoryRepository,
			ComplaintRepository complaintRepository,
			CorporateRepository corporateRepository,
			ReferralSourceRepository referralSourceRepository,
			ServiceGroupRepository serviceGroupRepository,
			ServiceMasterRepository serviceMasterRepository,
			TariffPlanRepository tariffPlanRepository,
			ServiceRateRepository serviceRateRepository,
			VisitPolicyRepository visitPolicyRepository,
			DiscountPolicyRepository discountPolicyRepository,
			PrintTemplateRepository printTemplateRepository) {
		this.definitions = buildDefinitions(
				departmentRepository,
				unitRepository,
				designationRepository,
				doctorRepository,
				patientCategoryRepository,
				visitCategoryRepository,
				complaintRepository,
				corporateRepository,
				referralSourceRepository,
				serviceGroupRepository,
				serviceMasterRepository,
				tariffPlanRepository,
				serviceRateRepository,
				visitPolicyRepository,
				discountPolicyRepository,
				printTemplateRepository);
	}

	public List<MasterDefinition> definitions() {
		return List.copyOf(definitions.values());
	}

	public Map<String, List<MasterDefinition>> groupedDefinitions() {
		Map<String, List<MasterDefinition>> grouped = new LinkedHashMap<>();
		for (MasterDefinition definition : definitions.values()) {
			grouped.computeIfAbsent(definition.menuGroup(), key -> new ArrayList<>()).add(definition);
		}
		return grouped;
	}

	public MasterDefinition definition(String slug) {
		MasterDefinition definition = definitions.get(slug);
		if (definition == null) {
			throw new IllegalArgumentException("Unknown master: " + slug);
		}
		return definition;
	}

	@Transactional(readOnly = true)
	public List<Object> search(String slug, Long branchId, String status, String query) {
		MasterDefinition definition = definition(slug);
		String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		return repository(definition).findAll().stream()
				.filter(record -> Objects.equals(read(record, "branchId"), branchId))
				.filter(record -> !Boolean.TRUE.equals(read(record, "deleted")))
				.filter(record -> matchesStatus(record, status))
				.filter(record -> matchesQuery(definition, record, normalizedQuery))
				.sorted(recordComparator(definition))
				.map(Object.class::cast)
				.toList();
	}

	@Transactional(readOnly = true)
	public Optional<Object> find(String slug, Long id) {
		return repository(definition(slug)).findById(id).map(Object.class::cast);
	}

	public Object create(String slug, Long branchId, MultiValueMap<String, String> form) {
		MasterDefinition definition = definition(slug);
		Object record = instantiate(definition.entityClass());
		write(record, "branchId", branchId);
		write(record, "createdAt", Instant.now());
		write(record, "active", true);
		writeForm(definition, record, form, false);
		validate(definition, record, null);
		Object saved = repository(definition).save(record);
		enforcePostSaveRules(definition, saved);
		return saved;
	}

	public Object update(String slug, Long id, MultiValueMap<String, String> form) {
		MasterDefinition definition = definition(slug);
		Object existing = repository(definition).findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Record not found"));
		if ("service-rate".equals(definition.slug())) {
			return versionServiceRate(definition, existing, form);
		}
		writeForm(definition, existing, form, true);
		write(existing, "updatedAt", Instant.now());
		validate(definition, existing, id);
		Object saved = repository(definition).save(existing);
		enforcePostSaveRules(definition, saved);
		return saved;
	}

	public void deactivate(String slug, Long id) {
		MasterDefinition definition = definition(slug);
		Object existing = repository(definition).findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Record not found"));
		write(existing, "active", false);
		write(existing, "updatedAt", Instant.now());
		repository(definition).save(existing);
	}

	public Object read(Object target, String fieldName) {
		Field field = findField(target.getClass(), fieldName);
		ReflectionUtils.makeAccessible(field);
		return ReflectionUtils.getField(field, target);
	}

	public String display(Object target, String fieldName) {
		Object value = read(target, fieldName);
		return value == null ? "" : value.toString();
	}

	private Object versionServiceRate(MasterDefinition definition, Object existing, MultiValueMap<String, String> form) {
		Object replacement = instantiate(definition.entityClass());
		copyEditableState(definition, existing, replacement);
		writeForm(definition, replacement, form, false);
		write(replacement, "id", null);
		write(replacement, "createdAt", Instant.now());
		write(replacement, "updatedAt", null);
		write(replacement, "version", 0L);
		write(existing, "effectiveTo", ((LocalDate) read(replacement, "effectiveFrom")).minusDays(1));
		write(existing, "active", false);
		write(existing, "updatedAt", Instant.now());
		validate(definition, replacement, null);
		repository(definition).save(existing);
		return repository(definition).save(replacement);
	}

	private void copyEditableState(MasterDefinition definition, Object source, Object target) {
		for (MasterField field : definition.fields()) {
			write(target, field.name(), read(source, field.name()));
		}
		write(target, "branchId", read(source, "branchId"));
		write(target, "active", true);
	}

	private void validate(MasterDefinition definition, Object record, Long currentId) {
		for (MasterField field : definition.fields()) {
			Object value = read(record, field.name());
			if (field.required() && value == null) {
				throw new IllegalArgumentException(field.label() + " is required");
			}
			if (field.required() && value instanceof String text && !StringUtils.hasText(text)) {
				throw new IllegalArgumentException(field.label() + " is required");
			}
		}
		if ("tariff-plan".equals(definition.slug())) {
			validateTariffOverlap(definition, record, currentId);
		}
		validateUniqueCode(definition, record, currentId);
		if ("discount-policy".equals(definition.slug()) && read(record, "validFrom") == null) {
			throw new IllegalArgumentException("Valid From is required");
		}
	}

	private void validateUniqueCode(MasterDefinition definition, Object record, Long currentId) {
		Long branchId = (Long) read(record, "branchId");
		Object code = read(record, definition.codeField());
		if (code == null) {
			return;
		}
		boolean duplicate = repository(definition).findAll().stream()
				.filter(other -> !Objects.equals(read(other, "id"), currentId))
				.filter(other -> Objects.equals(read(other, "branchId"), branchId))
				.filter(other -> !Boolean.TRUE.equals(read(other, "deleted")))
				.anyMatch(other -> code.toString().equalsIgnoreCase(display(other, definition.codeField())));
		if (duplicate) {
			throw new IllegalArgumentException(definition.title() + " code already exists");
		}
	}

	private void validateTariffOverlap(MasterDefinition definition, Object record, Long currentId) {
		Long branchId = (Long) read(record, "branchId");
		Long patientCategoryId = (Long) read(record, "patientCategoryId");
		Long corporateId = (Long) read(record, "corporateId");
		LocalDate from = (LocalDate) read(record, "validFrom");
		LocalDate to = (LocalDate) read(record, "validTo");
		if (from == null) {
			throw new IllegalArgumentException("Valid From is required");
		}
		boolean overlaps = repository(definition).findAll().stream()
				.filter(other -> !Objects.equals(read(other, "id"), currentId))
				.filter(other -> Objects.equals(read(other, "branchId"), branchId))
				.filter(other -> Objects.equals(read(other, "patientCategoryId"), patientCategoryId))
				.filter(other -> Objects.equals(read(other, "corporateId"), corporateId))
				.filter(other -> Boolean.TRUE.equals(read(other, "active")))
				.filter(other -> !Boolean.TRUE.equals(read(other, "deleted")))
				.anyMatch(other -> rangesOverlap(from, to, (LocalDate) read(other, "validFrom"), (LocalDate) read(other, "validTo")));
		if (overlaps) {
			throw new IllegalArgumentException("Tariff plan dates overlap with an existing active plan");
		}
	}

	private boolean rangesOverlap(LocalDate from, LocalDate to, LocalDate otherFrom, LocalDate otherTo) {
		LocalDate leftTo = to == null ? LocalDate.MAX : to;
		LocalDate rightTo = otherTo == null ? LocalDate.MAX : otherTo;
		return !from.isAfter(rightTo) && !otherFrom.isAfter(leftTo);
	}

	private void enforcePostSaveRules(MasterDefinition definition, Object saved) {
		if (!"print-template".equals(definition.slug())) {
			return;
		}
		if (!Boolean.TRUE.equals(read(saved, "defaultTemplate")) || !Boolean.TRUE.equals(read(saved, "active"))) {
			return;
		}
		Long savedId = (Long) read(saved, "id");
		Long branchId = (Long) read(saved, "branchId");
		String templateType = (String) read(saved, "templateType");
		repository(definition).findAll().stream()
				.filter(other -> !Objects.equals(read(other, "id"), savedId))
				.filter(other -> Objects.equals(read(other, "branchId"), branchId))
				.filter(other -> Objects.equals(read(other, "templateType"), templateType))
				.filter(other -> Boolean.TRUE.equals(read(other, "defaultTemplate")))
				.forEach(other -> {
					write(other, "defaultTemplate", false);
					write(other, "updatedAt", Instant.now());
					repository(definition).save(other);
				});
	}

	private void writeForm(MasterDefinition definition, Object record, MultiValueMap<String, String> form, boolean update) {
		for (MasterField field : definition.fields()) {
			if (update && field.immutable()) {
				continue;
			}
			write(record, field.name(), convertValue(record.getClass(), field, form.getFirst(field.name())));
		}
	}

	private Object convertValue(Class<?> targetClass, MasterField field, String raw) {
		Field entityField = findField(targetClass, field.name());
		Class<?> targetType = entityField.getType();
		if (field.type() == MasterFieldType.BOOLEAN) {
			return "true".equalsIgnoreCase(raw) || "on".equalsIgnoreCase(raw);
		}
		if (!StringUtils.hasText(raw)) {
			return targetType.isPrimitive() ? primitiveDefault(targetType) : null;
		}
		String value = raw.trim();
		if (targetType == String.class) {
			return value;
		}
		if (targetType == Long.class || targetType == long.class) {
			return Long.valueOf(value);
		}
		if (targetType == Integer.class || targetType == int.class) {
			return Integer.valueOf(value);
		}
		if (targetType == BigDecimal.class) {
			return new BigDecimal(value);
		}
		if (targetType == LocalDate.class) {
			return LocalDate.parse(value);
		}
		throw new IllegalArgumentException("Unsupported field type: " + targetType.getName());
	}

	private Object primitiveDefault(Class<?> targetType) {
		if (targetType == boolean.class) {
			return false;
		}
		if (targetType == int.class) {
			return 0;
		}
		if (targetType == long.class) {
			return 0L;
		}
		throw new IllegalArgumentException("Unsupported primitive field type: " + targetType.getName());
	}

	private boolean matchesStatus(Object record, String status) {
		boolean active = Boolean.TRUE.equals(read(record, "active"));
		if ("active".equalsIgnoreCase(status) || !StringUtils.hasText(status)) {
			return active;
		}
		if ("inactive".equalsIgnoreCase(status)) {
			return !active;
		}
		return true;
	}

	private boolean matchesQuery(MasterDefinition definition, Object record, String query) {
		if (!StringUtils.hasText(query)) {
			return true;
		}
		for (String field : List.of(definition.codeField(), definition.nameField())) {
			Object value = read(record, field);
			if (value != null && value.toString().toLowerCase(Locale.ROOT).contains(query)) {
				return true;
			}
		}
		return false;
	}

	private Comparator<Object> recordComparator(MasterDefinition definition) {
		return Comparator
				.comparing((Object record) -> read(record, "active") == Boolean.TRUE ? 0 : 1)
				.thenComparing(record -> display(record, definition.nameField()), String.CASE_INSENSITIVE_ORDER);
	}

	@SuppressWarnings("unchecked")
	private JpaRepository<Object, Long> repository(MasterDefinition definition) {
		return (JpaRepository<Object, Long>) definition.repository();
	}

	private Object instantiate(Class<?> entityClass) {
		try {
			return entityClass.getDeclaredConstructor().newInstance();
		}
		catch (ReflectiveOperationException ex) {
			throw new IllegalStateException("Cannot create " + entityClass.getSimpleName(), ex);
		}
	}

	private Field findField(Class<?> type, String fieldName) {
		Field field = ReflectionUtils.findField(type, fieldName);
		if (field == null) {
			throw new IllegalArgumentException("Unknown field " + fieldName + " on " + type.getSimpleName());
		}
		return field;
	}

	private void write(Object target, String fieldName, Object value) {
		Field field = findField(target.getClass(), fieldName);
		ReflectionUtils.makeAccessible(field);
		ReflectionUtils.setField(field, target, value);
	}

	private Map<String, MasterDefinition> buildDefinitions(
			DepartmentRepository departmentRepository,
			UnitRepository unitRepository,
			DesignationRepository designationRepository,
			DoctorRepository doctorRepository,
			PatientCategoryRepository patientCategoryRepository,
			VisitCategoryRepository visitCategoryRepository,
			ComplaintRepository complaintRepository,
			CorporateRepository corporateRepository,
			ReferralSourceRepository referralSourceRepository,
			ServiceGroupRepository serviceGroupRepository,
			ServiceMasterRepository serviceMasterRepository,
			TariffPlanRepository tariffPlanRepository,
			ServiceRateRepository serviceRateRepository,
			VisitPolicyRepository visitPolicyRepository,
			DiscountPolicyRepository discountPolicyRepository,
			PrintTemplateRepository printTemplateRepository) {
		Map<String, MasterDefinition> map = new LinkedHashMap<>();
		add(map, new MasterDefinition("corporate", "Corporate Master", "Master", Corporate.class, corporateRepository,
				"corporateCode", "corporateName", corporateFields(),
				List.of("corporateCode", "corporateName", "corporateType", "mobile", "creditAllowed", "creditLimit", "active")));
		add(map, new MasterDefinition("department", "Department Master", "Organization Setup", Department.class, departmentRepository,
				"departmentCode", "departmentName", departmentFields(), List.of("departmentCode", "departmentName", "departmentType", "opdEnabled", "ipdEnabled", "active")));
		add(map, new MasterDefinition("unit", "Unit Master", "Organization Setup", Unit.class, unitRepository,
				"unitCode", "unitName", fields(
						code("unitCode", "Unit Code"), text("unitName", "Unit Name"), number("departmentId", "Department Id"), bool("active", "Active")),
				List.of("unitCode", "unitName", "departmentId", "active")));
		add(map, new MasterDefinition("designation", "Designation Master", "Organization Setup", Designation.class, designationRepository,
				"designationCode", "designationName", fields(
						code("designationCode", "Designation Code"), text("designationName", "Designation Name"),
						select("designationGroup", "Designation Group", "DOCTOR", "NURSING", "PARAMEDICAL", "ADMIN", "BILLING", "ACCOUNTS", "PHARMACY", "HOUSEKEEPING", "OTHER"),
						bool("active", "Active")),
				List.of("designationCode", "designationName", "designationGroup", "active")));
		add(map, new MasterDefinition("doctor", "Doctor Profile Master", "Doctor / Clinical Setup", Doctor.class, doctorRepository,
				"doctorCode", "displayName", doctorFields(), List.of("doctorCode", "displayName", "mobile", "qualification", "specialization", "active")));
		add(map, new MasterDefinition("visit-category", "Visit Category Master", "Doctor / Clinical Setup", VisitCategory.class, visitCategoryRepository,
				"categoryCode", "categoryName", visitCategoryFields(), List.of("categoryCode", "categoryName", "validityDays", "queuePriority", "active")));
		add(map, new MasterDefinition("complaint", "Complaint Master", "Doctor / Clinical Setup", Complaint.class, complaintRepository,
				"complaintCode", "complaintName", fields(
						code("complaintCode", "Complaint Code"), text("complaintName", "Complaint Name"), text("complaintGroup", "Complaint Group"),
						bool("severityApplicable", "Severity Applicable"), bool("durationRequired", "Duration Required"), number("sortOrder", "Sort Order"), bool("active", "Active")),
				List.of("complaintCode", "complaintName", "complaintGroup", "active")));
		add(map, new MasterDefinition("referral-source", "Referral Master", "Master", ReferralSource.class, referralSourceRepository,
				"referralCode", "referralName", fields(
						code("referralCode", "Referral Code"), text("referralName", "Referral Name"),
						select("referralType", "Referral Type", "DOCTOR", "HOSPITAL", "CLINIC", "LAB", "STAFF", "PATIENT", "AGENT", "CORPORATE", "ONLINE", "WALK_IN", "OTHER"),
						MasterField.text("contactPerson", "Contact Person", false, false), MasterField.text("mobile", "Mobile", false, false),
						MasterField.text("email", "Email", false, false), MasterField.textarea("address", "Address", false),
						MasterField.text("city", "City", false, false), bool("commissionApplicable", "Commission Applicable"),
						bool("tdsApplicable", "TDS Applicable"), bool("active", "Active")),
				List.of("referralCode", "referralName", "referralType", "mobile", "active")));
		add(map, new MasterDefinition("patient-category", "Patient Category Master", "Patient / Payer Setup", PatientCategory.class, patientCategoryRepository,
				"categoryCode", "categoryName", patientCategoryFields(), List.of("categoryCode", "categoryName", "payerType", "defaultBillingMode", "active")));
		add(map, new MasterDefinition("service-group", "Service Group Master", "Billing & Tariff Setup", ServiceGroup.class, serviceGroupRepository,
				"groupCode", "groupName", serviceGroupFields(), List.of("groupCode", "groupName", "groupType", "active")));
		add(map, new MasterDefinition("service", "Service Master", "Billing & Tariff Setup", ServiceMaster.class, serviceMasterRepository,
				"serviceCode", "serviceName", serviceFields(), List.of("serviceCode", "serviceName", "serviceType", "billable", "active")));
		add(map, new MasterDefinition("tariff-plan", "Tariff Plan", "Billing & Tariff Setup", TariffPlan.class, tariffPlanRepository,
				"tariffCode", "tariffName", tariffPlanFields(), List.of("tariffCode", "tariffName", "payerType", "validFrom", "validTo", "active")));
		add(map, new MasterDefinition("service-rate", "Service Rate", "Billing & Tariff Setup", ServiceRate.class, serviceRateRepository,
				"serviceId", "serviceId", serviceRateFields(), List.of("tariffPlanId", "serviceId", "rate", "effectiveFrom", "effectiveTo", "active")));
		add(map, new MasterDefinition("visit-policy", "Visit Policy", "Billing & Tariff Setup", VisitPolicy.class, visitPolicyRepository,
				"visitCategoryId", "visitCategoryId", visitPolicyFields(), List.of("visitCategoryId", "patientCategoryId", "autoCreateBill", "autoGenerateToken", "active")));
		add(map, new MasterDefinition("discount-policy", "Discount Policy", "Billing & Tariff Setup", DiscountPolicy.class, discountPolicyRepository,
				"policyCode", "policyName", discountPolicyFields(), List.of("policyCode", "policyName", "discountType", "discountValue", "validFrom", "active")));
		add(map, new MasterDefinition("print-template", "Print Template", "Print Setup", PrintTemplate.class, printTemplateRepository,
				"templateCode", "templateName", printTemplateFields(), List.of("templateCode", "templateName", "templateType", "paperSize", "defaultTemplate", "active")));
		return map;
	}

	private void add(Map<String, MasterDefinition> map, MasterDefinition definition) {
		map.put(definition.slug(), definition);
	}

	private List<MasterField> departmentFields() {
		return fields(code("departmentCode", "Department Code"), text("departmentName", "Department Name"),
				select("departmentType", "Department Type", "CLINICAL", "DIAGNOSTIC", "ADMIN", "NURSING", "PHARMACY", "STORE", "BILLING", "ACCOUNTS", "SUPPORT"),
				number("parentDepartmentId", "Parent Department Id"), bool("opdEnabled", "OPD Enabled"), bool("ipdEnabled", "IPD Enabled"),
				bool("labEnabled", "Lab Enabled"), bool("radiologyEnabled", "Radiology Enabled"), bool("pharmacyEnabled", "Pharmacy Enabled"),
				bool("billingEnabled", "Billing Enabled"), number("sortOrder", "Sort Order"), bool("active", "Active"));
	}

	private List<MasterField> doctorFields() {
		return fields(code("doctorCode", "Doctor Code"), text("displayName", "Display Name"), text("firstName", "First Name"),
				MasterField.text("middleName", "Middle Name", false, false), MasterField.text("lastName", "Last Name", false, false),
				select("gender", "Gender", "MALE", "FEMALE", "OTHER"), MasterField.text("mobile", "Mobile", false, false),
				MasterField.text("email", "Email", false, false), MasterField.text("qualification", "Qualification", false, false),
				MasterField.text("specialization", "Specialization", false, false), MasterField.text("registrationNo", "Registration No", false, false),
				number("primaryDepartmentId", "Primary Department Id"), number("unitId", "Unit Id"), bool("opdAllowed", "OPD Allowed"),
				bool("ipdAllowed", "IPD Allowed"), bool("surgeryAllowed", "Surgery Allowed"), bool("emergencyAllowed", "Emergency Allowed"),
				number("consultationServiceId", "Consultation Service Id"), bool("shareApplicable", "Share Applicable"),
				select("shareType", "Share Type", "PERCENTAGE", "FIXED_AMOUNT"), MasterField.decimal("shareValue", "Share Value", false), bool("active", "Active"));
	}

	private List<MasterField> patientCategoryFields() {
		return fields(code("categoryCode", "Category Code"), text("categoryName", "Category Name"),
				select("payerType", "Payer Type", "SELF", "INSURANCE", "TPA", "GOVERNMENT", "CORPORATE", "STAFF", "CHARITY", "OTHER"),
				bool("creditAllowed", "Credit Allowed"), bool("approvalRequired", "Approval Required"), bool("documentRequired", "Document Required"),
				select("defaultBillingMode", "Default Billing Mode", "CASH", "CASHLESS", "CREDIT"), number("sortOrder", "Sort Order"), bool("active", "Active"));
	}

	private List<MasterField> corporateFields() {
		return fields(
				code("corporateCode", "Corporate Code"),
				text("corporateName", "Corporate Name"),
				select("corporateType", "Corporate Type", "CORPORATE", "TPA", "INSURANCE", "GOVERNMENT", "PSU", "RAILWAY", "ECHS", "CGHS", "ESIC", "AYUSHMAN", "OTHER"),
				MasterField.text("contactPerson", "Contact Person", false, false),
				MasterField.text("mobile", "Mobile", false, false),
				MasterField.text("email", "Email", false, false),
				MasterField.text("gstin", "GSTIN", false, false),
				MasterField.text("panNo", "PAN No", false, false),
				MasterField.text("addressLine1", "Address Line 1", false, false),
				MasterField.text("addressLine2", "Address Line 2", false, false),
				MasterField.text("city", "City", false, false),
				MasterField.text("district", "District", false, false),
				MasterField.text("state", "State", false, false),
				MasterField.text("pincode", "Pincode", false, false),
				bool("creditAllowed", "Credit Allowed"),
				MasterField.decimal("creditLimit", "Credit Limit", false),
				number("creditDays", "Credit Days"),
				bool("approvalRequired", "Approval Required"),
				bool("documentRequired", "Document Required"),
				bool("active", "Active"));
	}

	private List<MasterField> visitCategoryFields() {
		return fields(code("categoryCode", "Category Code"), text("categoryName", "Category Name"), number("validityDays", "Validity Days"),
				bool("chargeRequired", "Charge Required"), bool("registrationFeeRequired", "Registration Fee Required"),
				bool("consultationFeeRequired", "Consultation Fee Required"), bool("requiresOldVisit", "Requires Old Visit"),
				bool("requiresDoctor", "Requires Doctor"), bool("emergencyFlag", "Emergency Flag"), number("queuePriority", "Queue Priority"),
				number("sortOrder", "Sort Order"), bool("active", "Active"));
	}

	private List<MasterField> serviceGroupFields() {
		return fields(code("groupCode", "Group Code"), text("groupName", "Group Name"),
				select("groupType", "Group Type", "OPD", "IPD", "LAB", "RADIOLOGY", "PROCEDURE", "PHARMACY", "PACKAGE", "OTHER"),
				number("parentGroupId", "Parent Group Id"), number("sortOrder", "Sort Order"), bool("active", "Active"));
	}

	private List<MasterField> serviceFields() {
		return fields(code("serviceCode", "Service Code"), text("serviceName", "Service Name"), number("serviceGroupId", "Service Group Id"),
				select("serviceType", "Service Type", "REGISTRATION", "CONSULTATION", "LAB", "RADIOLOGY", "PROCEDURE", "BED", "NURSING", "OT", "PACKAGE", "PHARMACY", "OTHER"),
				number("departmentId", "Department Id"), bool("doctorRequired", "Doctor Required"), bool("taxable", "Taxable"),
				MasterField.text("taxCategory", "Tax Category", false, false), MasterField.decimal("gstRate", "GST Rate", false),
				bool("billable", "Billable"), bool("autoPostAccount", "Auto Post Account"), bool("active", "Active"));
	}

	private List<MasterField> tariffPlanFields() {
		return fields(code("tariffCode", "Tariff Code"), text("tariffName", "Tariff Name"),
				select("payerType", "Payer Type", "SELF", "TPA", "INSURANCE", "GOVERNMENT", "CORPORATE", "STAFF"),
				number("patientCategoryId", "Patient Category Id"), number("corporateId", "Corporate Id"), MasterField.date("validFrom", "Valid From", true),
				MasterField.date("validTo", "Valid To", false), bool("active", "Active"));
	}

	private List<MasterField> serviceRateFields() {
		return fields(number("tariffPlanId", "Tariff Plan Id"), number("serviceId", "Service Id"), MasterField.decimal("rate", "Rate", true),
				MasterField.decimal("emergencyRate", "Emergency Rate", false), MasterField.decimal("nightRate", "Night Rate", false),
				MasterField.date("effectiveFrom", "Effective From", true), MasterField.date("effectiveTo", "Effective To", false),
				bool("approvalRequired", "Approval Required"), bool("active", "Active"));
	}

	private List<MasterField> visitPolicyFields() {
		return fields(number("visitCategoryId", "Visit Category Id"), number("patientCategoryId", "Patient Category Id"),
				bool("sameDoctorRequired", "Same Doctor Required"), bool("sameDepartmentRequired", "Same Department Required"),
				bool("allowMultipleSameDay", "Allow Multiple Same Day"), bool("autoCreateBill", "Auto Create Bill"),
				bool("autoGenerateToken", "Auto Generate Token"), number("registrationServiceId", "Registration Service Id"),
				number("consultationServiceId", "Consultation Service Id"), bool("active", "Active"));
	}

	private List<MasterField> discountPolicyFields() {
		return fields(code("policyCode", "Policy Code"), text("policyName", "Policy Name"), number("patientCategoryId", "Patient Category Id"),
				number("serviceGroupId", "Service Group Id"), number("serviceId", "Service Id"),
				select("discountType", "Discount Type", "PERCENTAGE", "FIXED_AMOUNT"), MasterField.decimal("discountValue", "Discount Value", true),
				MasterField.decimal("maxDiscountAmount", "Max Discount Amount", false), bool("approvalRequired", "Approval Required"),
				MasterField.text("workflowCode", "Workflow Code", false, false), MasterField.date("validFrom", "Valid From", true),
				MasterField.date("validTo", "Valid To", false), bool("active", "Active"));
	}

	private List<MasterField> printTemplateFields() {
		return fields(code("templateCode", "Template Code"), text("templateName", "Template Name"),
				select("templateType", "Template Type", "OPD_SLIP", "PRESCRIPTION", "BILL", "RECEIPT", "LAB_REPORT", "RADIOLOGY_REPORT", "DISCHARGE_SUMMARY", "PHARMACY_BILL"),
				select("paperSize", "Paper Size", "A4", "A5", "THERMAL_80MM", "THERMAL_58MM"), select("orientation", "Orientation", "PORTRAIT", "LANDSCAPE"),
				bool("headerEnabled", "Header Enabled"), bool("footerEnabled", "Footer Enabled"), MasterField.textarea("templateBody", "Template Body", true),
				bool("defaultTemplate", "Default Template"), bool("active", "Active"));
	}

	private List<MasterField> fields(MasterField... fields) {
		return new ArrayList<>(List.of(fields));
	}

	private MasterField code(String name, String label) {
		return MasterField.text(name, label, true, true);
	}

	private MasterField text(String name, String label) {
		return MasterField.text(name, label, true, false);
	}

	private MasterField number(String name, String label) {
		return MasterField.number(name, label, false);
	}

	private MasterField bool(String name, String label) {
		return MasterField.bool(name, label);
	}

	private MasterField select(String name, String label, String... options) {
		return MasterField.select(name, label, true, List.of(options));
	}
}
