package ru.yurko.exam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.service.UserResumeService;

import java.util.List;

@Controller
@RequestMapping("/my-resumes")
@RequiredArgsConstructor
public class UserResumeController {
    private final UserResumeService userResumeService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails user, Model model) {
        List<Resume> resumes = userResumeService.getUserResumes(user.getUsername());
        model.addAttribute("resumes", resumes);
        return "my-resumes";
    }

    @GetMapping("/{id}/continue")
    public String continueEdit(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        Resume resume = userResumeService.findByIdAndCheck(id, user.getUsername());
        // Если черновик не дошёл до конца, открываем последний незаполненный шаг
        int nextStep = Math.min(resume.getCurrentStepIndex(),
                resume.getAnswers().isEmpty() ? 0 : resume.getCurrentStepIndex());
        return "redirect:/resume/" + id + "/step/" + nextStep;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails user,
                         RedirectAttributes ra) {
        try {
            userResumeService.deleteResume(id, user.getUsername());
            ra.addFlashAttribute("success", "Резюме успешно удалено");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/my-resumes";
    }
}
