package ru.yurko.exam.service.export;

import ru.yurko.exam.model.Resume;
import ru.yurko.exam.model.ResumeStep;
import java.util.List;

public interface ResumeExporter {
    byte[] export(Resume resume, List<ResumeStep> steps);
    String getFormatName(); // PDF, DOCX
    String getExtension();  // pdf, docx
}
