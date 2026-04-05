package ru.yurko.exam.dto;

public record WizardFieldDTO(
        Long id, String label, String type, boolean required, String placeholder, String currentValue) {}
