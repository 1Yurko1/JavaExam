package ru.yurko.exam.dto;

import java.util.List;

public record ReviewDTO(Long resumeId, String templateName, List<ReviewSectionDTO> sections) {}
