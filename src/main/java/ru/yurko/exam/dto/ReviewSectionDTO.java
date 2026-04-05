package ru.yurko.exam.dto;

import java.util.List;

public record ReviewSectionDTO(String stepTitle, List<ReviewFieldDTO> fields) {}
