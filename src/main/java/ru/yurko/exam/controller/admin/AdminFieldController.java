package ru.yurko.exam.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yurko.exam.model.FieldType;
import ru.yurko.exam.model.ResumeField;
import ru.yurko.exam.service.AdminFieldService;

@Controller
@RequestMapping("/admin/steps/{stepId}/fields")
@RequiredArgsConstructor
public class AdminFieldController {
    private final AdminFieldService fieldService;

    // Список полей шага
    @GetMapping
    public String listFields(@PathVariable Long stepId, Model model) {
        model.addAttribute("stepId", stepId);
        model.addAttribute("fields", fieldService.getFieldsByStepId(stepId));
        model.addAttribute("fieldTypes", FieldType.values());
        return "admin/fields/list";
    }

    // Форма добавления (GET)
    @GetMapping("/new")
    public String newForm(@PathVariable Long stepId, Model model) {
        model.addAttribute("stepId", stepId);
        model.addAttribute("field", new ResumeField());
        model.addAttribute("fieldTypes", FieldType.values());
        return "admin/fields/form";
    }

    // Создание поля (POST)
    @PostMapping("/new")
    public String createField(@PathVariable Long stepId,
                              @Valid @ModelAttribute("field") ResumeField field,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "admin/fields/form";
        }
        fieldService.create(stepId, field);
        ra.addFlashAttribute("success", "Поле успешно добавлено");
        return "redirect:/admin/steps/" + stepId + "/fields";
    }

    // Форма редактирования (GET)
    @GetMapping("/{fieldId}/edit")
    public String showEditFieldForm(@PathVariable Long stepId, @PathVariable Long fieldId, Model model) {
        model.addAttribute("stepId", stepId);
        model.addAttribute("field", fieldService.findById(fieldId));
        model.addAttribute("fieldTypes", FieldType.values());
        return "admin/fields/form";
    }

    // Обновление поля (POST)
    @PostMapping("/{fieldId}/edit")
    public String updateField(@PathVariable Long stepId,
                              @PathVariable Long fieldId,
                              @Valid @ModelAttribute("field") ResumeField field,
                              BindingResult result,
                              RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "admin/fields/form";
        }
        fieldService.update(fieldId, field);
        ra.addFlashAttribute("success", "Поле обновлено");
        return "redirect:/admin/steps/" + stepId + "/fields";
    }

    // Удаление поля (POST)
    @PostMapping("/{fieldId}/delete")
    public String deleteField(@PathVariable Long stepId, @PathVariable Long fieldId, RedirectAttributes ra) {
        fieldService.delete(fieldId);
        ra.addFlashAttribute("success", "Поле удалено");
        return "redirect:/admin/steps/" + stepId + "/fields";
    }
}
