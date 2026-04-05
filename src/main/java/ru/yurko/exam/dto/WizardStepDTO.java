package ru.yurko.exam.dto;

import java.util.List;

public record WizardStepDTO(
        Long stepId, String title, int index, int totalSteps, List<WizardFieldDTO> fields) {}
