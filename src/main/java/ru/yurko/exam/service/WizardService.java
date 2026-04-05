package ru.yurko.exam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.dto.*;
import ru.yurko.exam.model.*;
import ru.yurko.exam.repository.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WizardService {
    private final ResumeRepository resumeRepo;
    private final ResumeStepRepository stepRepo;
    private final ResumeFieldRepository fieldRepo;
    private final ResumeAnswerRepository answerRepo;

    private List<ResumeStep> getActiveSteps() {
        return stepRepo.findByIsActiveTrueOrderByOrderIndexAsc();
    }

    // Проверка владения с использованием JOIN FETCH-запроса
    private Resume findAndCheckOwnership(Long resumeId, String username) {
        return resumeRepo.findByIdAndUserUsername(resumeId, username)
                .orElseThrow(() -> new IllegalArgumentException("Резюме не найдено или доступ запрещён"));
    }

    public WizardStepDTO getStepConfig(Long resumeId, int stepIndex, String username) {
        List<ResumeStep> steps = getActiveSteps();
        if (steps.isEmpty()) {
            throw new IllegalStateException("Конфигурация резюме пуста. Обратитесь к администратору.");
        }

        Resume resume = findAndCheckOwnership(resumeId, username);
        if (stepIndex < 0 || stepIndex >= steps.size()) {
            throw new IllegalArgumentException("Некорректный номер шага: " + stepIndex);
        }

        ResumeStep step = steps.get(stepIndex);
        List<WizardFieldDTO> fieldDTOs = step.getFields().stream().map(f -> {
            String val = answerRepo.findByResumeIdAndFieldId(resumeId, f.getId())
                    .map(ResumeAnswer::getValue).orElse("");
            return new WizardFieldDTO(f.getId(), f.getLabel(), f.getFieldType().name(),
                    f.getRequired(), f.getPlaceholder(), val);
        }).toList();

        return new WizardStepDTO(step.getId(), step.getTitle(), stepIndex, steps.size(), fieldDTOs);
    }

    @Transactional
    public void submitStep(Long resumeId, int stepIndex, Map<String, String> answers, String username) {
        List<ResumeStep> steps = getActiveSteps();
        if (steps.isEmpty()) {
            throw new IllegalStateException("Конфигурация резюме пуста.");
        }

        Resume resume = findAndCheckOwnership(resumeId, username);
        if (stepIndex < 0 || stepIndex >= steps.size()) {
            throw new IllegalArgumentException("Некорректный номер шага");
        }

        ResumeStep step = steps.get(stepIndex);
        for (ResumeField field : step.getFields()) {
            String submittedValue = answers.getOrDefault(String.valueOf(field.getId()), "").trim();
            if (field.getRequired() && submittedValue.isBlank()) {
                throw new IllegalArgumentException("Поле '" + field.getLabel() + "' обязательно");
            }
            ResumeAnswer answer = answerRepo.findByResumeIdAndFieldId(resumeId, field.getId())
                    .orElseGet(() -> {
                        ResumeAnswer newAnswer = new ResumeAnswer();
                        newAnswer.setResume(resume);
                        newAnswer.setField(field);
                        return newAnswer;
                    });
            answer.setValue(submittedValue);
            if (answer.getId() == null) {
                resume.getAnswers().add(answer);
            }
        }
        resume.setCurrentStepIndex(stepIndex + 1);
        if (resume.getCurrentStepIndex() >= steps.size()) {
            resume.setStatus(ResumeStatus.COMPLETED);
        }
        resumeRepo.save(resume);
    }

    public ReviewDTO buildReview(Long resumeId, String username) {
        List<ResumeStep> steps = getActiveSteps();
        if (steps.isEmpty()) {
            throw new IllegalStateException("Конфигурация резюме пуста.");
        }

        Resume resume = findAndCheckOwnership(resumeId, username);
        List<ResumeAnswer> answers = resume.getAnswers();

        List<ReviewSectionDTO> sections = steps.stream().map(step -> {
            List<ReviewFieldDTO> fields = step.getFields().stream().map(f -> {
                String val = answers.stream()
                        .filter(a -> a.getField().getId().equals(f.getId()))
                        .map(ResumeAnswer::getValue).findFirst().orElse("");
                return new ReviewFieldDTO(f.getLabel(), val);
            }).toList();
            return new ReviewSectionDTO(step.getTitle(), fields);
        }).toList();

        return new ReviewDTO(resume.getId(), resume.getTemplateName(), sections);
    }

    public boolean hasActiveSteps() {
        return !stepRepo.findByIsActiveTrueOrderByOrderIndexAsc().isEmpty();
    }

    @Transactional
    public void saveDraft(Long resumeId, int stepIndex, Map<String, String> answers, String username) {
        Resume resume = findAndCheckOwnership(resumeId, username);
        List<ResumeStep> steps = getActiveSteps();
        if (stepIndex < 0 || stepIndex >= steps.size()) throw new IllegalArgumentException("Некорректный шаг");

        ResumeStep step = steps.get(stepIndex);
        for (ResumeField field : step.getFields()) {
            String val = answers.getOrDefault(String.valueOf(field.getId()), "").trim();

            ResumeAnswer answer = answerRepo.findByResumeIdAndFieldId(resumeId, field.getId())
                    .orElseGet(() -> ResumeAnswer.builder().resume(resume).field(field).build());
            answer.setValue(val);
            if (answer.getId() == null) {
                resume.getAnswers().add(answer);
            }
        }
        resume.setStatus(ResumeStatus.DRAFT);
        // currentStepIndex НЕ меняем
        resumeRepo.save(resume);
    }
}
