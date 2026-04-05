package ru.yurko.exam.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yurko.exam.model.ResumeStep;
import ru.yurko.exam.service.AdminStepService;

@Controller
@RequestMapping("/admin/steps")
@RequiredArgsConstructor
public class AdminStepController {
    private final AdminStepService stepService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("steps", stepService.getAllSteps());
        return "admin/steps/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("step", new ResumeStep());
        model.addAttribute("actionUrl", "/admin/steps/new");
        return "admin/steps/form";
    }

    @PostMapping("/new")
    public String create(@Valid ResumeStep step, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "admin/steps/form";
        stepService.create(step);
        ra.addFlashAttribute("success", "Шаг успешно создан");
        return "redirect:/admin/steps";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ResumeStep step = stepService.getAllSteps().stream()
                .filter(s -> s.getId().equals(id)).findFirst().orElseThrow();
        model.addAttribute("step", step);
        model.addAttribute("actionUrl", "/admin/steps/" + id + "/edit");
        return "admin/steps/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid ResumeStep step, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "admin/steps/form";
        stepService.update(id, step);
        ra.addFlashAttribute("success", "Шаг обновлён");
        return "redirect:/admin/steps";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        stepService.delete(id);
        ra.addFlashAttribute("success", "Шаг удалён");
        return "redirect:/admin/steps";
    }

    @PostMapping("/{id}/move")
    public String move(@PathVariable Long id, @RequestParam boolean up, RedirectAttributes ra) {
        stepService.moveStep(id, up);
        return "redirect:/admin/steps";
    }
}
