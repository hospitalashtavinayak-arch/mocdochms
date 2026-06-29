package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "print_template", schema = "master")
public class PrintTemplate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String templateCode;

	@Column(nullable = false, length = 150)
	private String templateName;

	@Column(nullable = false, length = 60)
	private String templateType;

	@Column(nullable = false, length = 30)
	private String paperSize = "A4";

	@Column(nullable = false, length = 30)
	private String orientation = "PORTRAIT";

	@Column(nullable = false)
	private boolean headerEnabled = true;

	@Column(nullable = false)
	private boolean footerEnabled = true;

	@Lob
	@Column(nullable = false)
	private String templateBody;

	@Column(nullable = false)
	private boolean defaultTemplate;

	@Column(nullable = false)
	private boolean active = true;

	private Instant createdAt;
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getTemplateCode() { return templateCode; }
	public String getTemplateName() { return templateName; }
	public String getTemplateType() { return templateType; }
	public String getPaperSize() { return paperSize; }
	public String getOrientation() { return orientation; }
	public boolean isHeaderEnabled() { return headerEnabled; }
	public boolean isFooterEnabled() { return footerEnabled; }
	public String getTemplateBody() { return templateBody; }
	public boolean isDefaultTemplate() { return defaultTemplate; }
	public boolean isActive() { return active; }
}
