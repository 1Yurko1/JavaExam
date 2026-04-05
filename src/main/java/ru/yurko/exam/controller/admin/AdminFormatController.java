package ru.yurko.exam.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yurko.exam.model.ExportFormat;
import ru.yurko.exam.service.AdminFormatService;

@Controller
@RequestMapping("/admin/formats")
@RequiredArgsConstructor
public class AdminFormatController {
    private final AdminFormatService formatService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("formats", formatService.getAll());
        model.addAttribute("format", new ExportFormat());
        return "admin/formats/list";
    }

    @PostMapping("/new")
    public String create(ExportFormat format, RedirectAttributes ra) {
        formatService.create(format);
        ra.addFlashAttribute("success", "Формат добавлен");
        return "redirect:/admin/formats";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        formatService.toggleActive(id);
        ra.addFlashAttribute("success", "Статус формата изменён");
        return "redirect:/admin/formats";
    }
}
