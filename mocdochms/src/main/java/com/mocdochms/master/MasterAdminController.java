package com.mocdochms.master;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MasterAdminController {

	private static final Long DEFAULT_BRANCH_ID = 1L;

	private final MasterAdminService masterAdminService;

	public MasterAdminController(MasterAdminService masterAdminService) {
		this.masterAdminService = masterAdminService;
	}

	@ModelAttribute
	void commonModel(Model model) {
		model.addAttribute("masters", masterAdminService.definitions());
		model.addAttribute("masterGroups", masterAdminService.groupedDefinitions());
		model.addAttribute("admin", masterAdminService);
	}

	@GetMapping("/master")
	public String index() {
		return "redirect:/master/corporate";
	}

	@GetMapping("/master/{slug}")
	public String page(
			@PathVariable String slug,
			@RequestParam(defaultValue = "active") String status,
			@RequestParam(defaultValue = "") String q,
			Model model) {
		addPageModel(slug, status, q, model);
		return "master/index";
	}

	@GetMapping("/master/{slug}/rows")
	public String rows(
			@PathVariable String slug,
			@RequestParam(defaultValue = "active") String status,
			@RequestParam(defaultValue = "") String q,
			Model model) {
		addPageModel(slug, status, q, model);
		return "master/fragments :: rows";
	}

	@GetMapping("/master/{slug}/new")
	public String createForm(@PathVariable String slug, Model model) {
		model.addAttribute("definition", masterAdminService.definition(slug));
		model.addAttribute("record", null);
		model.addAttribute("mode", "create");
		model.addAttribute("formAction", "/master/" + slug);
		return "master/fragments :: form";
	}

	@GetMapping("/master/{slug}/{id}/edit")
	public String editForm(@PathVariable String slug, @PathVariable Long id, Model model) {
		model.addAttribute("definition", masterAdminService.definition(slug));
		model.addAttribute("record", masterAdminService.find(slug, id).orElseThrow());
		model.addAttribute("mode", "edit");
		model.addAttribute("formAction", "/master/" + slug + "/" + id);
		return "master/fragments :: form";
	}

	@PostMapping("/master/{slug}")
	public String create(
			@PathVariable String slug,
			@RequestParam MultiValueMap<String, String> form,
			RedirectAttributes redirectAttributes) {
		try {
			masterAdminService.create(slug, DEFAULT_BRANCH_ID, form);
			redirectAttributes.addFlashAttribute("message", "Record saved");
		}
		catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/master/" + slug;
	}

	@PostMapping("/master/{slug}/{id}")
	public String update(
			@PathVariable String slug,
			@PathVariable Long id,
			@RequestParam MultiValueMap<String, String> form,
			RedirectAttributes redirectAttributes) {
		try {
			masterAdminService.update(slug, id, form);
			redirectAttributes.addFlashAttribute("message", "Record updated");
		}
		catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/master/" + slug;
	}

	@PostMapping("/master/{slug}/{id}/deactivate")
	public String deactivate(@PathVariable String slug, @PathVariable Long id, RedirectAttributes redirectAttributes) {
		masterAdminService.deactivate(slug, id);
		redirectAttributes.addFlashAttribute("message", "Record deactivated");
		return "redirect:/master/" + slug;
	}

	private void addPageModel(String slug, String status, String q, Model model) {
		MasterDefinition definition = masterAdminService.definition(slug);
		model.addAttribute("definition", definition);
		model.addAttribute("records", masterAdminService.search(slug, DEFAULT_BRANCH_ID, status, q));
		model.addAttribute("status", status);
		model.addAttribute("q", q);
	}
}
