package com.mocdochms.master;

import java.util.List;

public record MasterField(
		String name,
		String label,
		MasterFieldType type,
		boolean required,
		boolean immutable,
		List<String> options) {

	public static MasterField text(String name, String label, boolean required, boolean immutable) {
		return new MasterField(name, label, MasterFieldType.TEXT, required, immutable, List.of());
	}

	public static MasterField number(String name, String label, boolean required) {
		return new MasterField(name, label, MasterFieldType.NUMBER, required, false, List.of());
	}

	public static MasterField decimal(String name, String label, boolean required) {
		return new MasterField(name, label, MasterFieldType.DECIMAL, required, false, List.of());
	}

	public static MasterField date(String name, String label, boolean required) {
		return new MasterField(name, label, MasterFieldType.DATE, required, false, List.of());
	}

	public static MasterField bool(String name, String label) {
		return new MasterField(name, label, MasterFieldType.BOOLEAN, false, false, List.of());
	}

	public static MasterField textarea(String name, String label, boolean required) {
		return new MasterField(name, label, MasterFieldType.TEXTAREA, required, false, List.of());
	}

	public static MasterField select(String name, String label, boolean required, List<String> options) {
		return new MasterField(name, label, MasterFieldType.SELECT, required, false, options);
	}
}
