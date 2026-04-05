package ru.yurko.exam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.model.ResumeField;
import ru.yurko.exam.model.ResumeStep;
import ru.yurko.exam.repository.ResumeFieldRepository;
import ru.yurko.exam.repository.ResumeStepRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminFieldService {

    private final ResumeFieldRepository fieldRepo;
    private final ResumeStepRepository stepRepo;

    // Получить все поля конкретного шага
    public List<ResumeField> getFieldsByStepId(Long stepId) {
        List<ResumeField> fields = fieldRepo.findByStep_IdOrderByFieldTypeAsc(stepId);
        System.out.println("Найдено полей для шага " + stepId + ": " + fields.size());
        return fields;
    }

    // Найти поле по ID
    public ResumeField findById(Long id) {
        return fieldRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Поле не найдено"));
    }

    @Transactional
    public ResumeField create(Long stepId, ResumeField field) {
        ResumeStep step = stepRepo.findById(stepId)
                .orElseThrow(() -> new IllegalArgumentException("Шаг не найден"));

        field.setStep(step);
        // Если required не установлен, по умолчанию false
        if (field.getRequired() == null) field.setRequired(false);

        return fieldRepo.save(field);
    }

    @Transactional
    public ResumeField update(Long fieldId, ResumeField updatedField) {
        ResumeField existing = fieldRepo.findById(fieldId)
                .orElseThrow(() -> new IllegalArgumentException("Поле не найдено"));

        existing.setLabel(updatedField.getLabel());
        existing.setFieldType(updatedField.getFieldType());
        existing.setRequired(updatedField.getRequired());
        existing.setPlaceholder(updatedField.getPlaceholder());

        return fieldRepo.save(existing);
    }

    @Transactional
    public void delete(Long fieldId) {
        fieldRepo.deleteById(fieldId);
    }
}
