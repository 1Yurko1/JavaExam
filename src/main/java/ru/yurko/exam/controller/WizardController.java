package ru.yurko.exam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yurko.exam.dto.WizardStepDTO;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.model.User;
import ru.yurko.exam.repository.ResumeRepository;
import ru.yurko.exam.repository.UserRepository;
import ru.yurko.exam.service.WizardService;

import java.util.Map;

@Controller
@RequestMapping("/resume")
@RequiredArgsConstructor
public class WizardController {
    private final WizardService wizardService;
    private final ResumeRepository resumeRepo;
    private final UserRepository userRepo;

    @GetMapping("/new")
    public String createNew(@AuthenticationPrincipal UserDetails userDetails) {
        // Проверка: есть ли активные шаги в системе
        if (!wizardService.hasActiveSteps()) {
            return "redirect:/resume/config-error";
        }

        User user = userRepo.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        Resume resume = Resume.builder()
                .user(user)
                .status(ru.yurko.exam.model.ResumeStatus.DRAFT)
                .currentStepIndex(0)
                .build();
        Resume saved = resumeRepo.save(resume);
        return "redirect:/resume/" + saved.getId() + "/step/0";
    }

    @GetMapping("/{resumeId}/step/{stepIndex}")
    public String getStep(@PathVariable Long resumeId, @PathVariable int stepIndex,
                          @AuthenticationPrincipal UserDetails user, Model model) {
        try {
            WizardStepDTO stepDTO = wizardService.getStepConfig(resumeId, stepIndex, user.getUsername());
            model.addAttribute("step", stepDTO);
            model.addAttribute("resumeId", resumeId);
            model.addAttribute("isLast", stepIndex + 1 >= stepDTO.totalSteps());
            return "wizard-step";
        } catch (IllegalStateException e) {
            return "redirect:/resume/config-error";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/{resumeId}/step/{stepIndex}")
    public String submitStep(@PathVariable Long resumeId, @PathVariable int stepIndex,
                             @RequestParam Map<String, String> answers,
                             @AuthenticationPrincipal UserDetails user,
                             RedirectAttributes redirect) {
        try {
            wizardService.submitStep(resumeId, stepIndex, answers, user.getUsername());
        } catch (IllegalStateException e) {
            return "redirect:/resume/config-error";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/resume/" + resumeId + "/step/" + stepIndex;
        }

        int totalSteps = wizardService.getStepConfig(resumeId, stepIndex, user.getUsername()).totalSteps();
        if (stepIndex + 1 >= totalSteps) {
            return "redirect:/resume/" + resumeId + "/review";
        }
        return "redirect:/resume/" + resumeId + "/step/" + (stepIndex + 1);
    }

    @GetMapping("/{resumeId}/review")
    public String getReview(@PathVariable Long resumeId, @AuthenticationPrincipal UserDetails user, Model model) {
        try {
            model.addAttribute("review", wizardService.buildReview(resumeId, user.getUsername()));
            model.addAttribute("resumeId", resumeId);
            return "wizard-review";
        } catch (IllegalStateException e) {
            return "redirect:/resume/config-error";
        }
    }

    @GetMapping("/config-error")
    public String configError() {
        return "config-error";
    }

    @PostMapping(
            value = "/{resumeId}/step/{stepIndex}/autosave",
            consumes = {"application/x-www-form-urlencoded", "multipart/form-data"},
            produces = "application/json"
    )
    @ResponseBody
    public Map<String, Object> autosave(
            @PathVariable Long resumeId,
            @PathVariable int stepIndex,
            @RequestParam Map<String, String> answers,
            @AuthenticationPrincipal UserDetails user) {
        try {
            wizardService.saveDraft(resumeId, stepIndex, answers, user.getUsername());
            return Map.of("success", true, "message", "Сохранено");
        } catch (Exception e) {
            e.printStackTrace(); // для отладки
            return Map.of("success", false, "message", e.getMessage());
        }
    }
}
