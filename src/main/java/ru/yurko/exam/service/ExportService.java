package ru.yurko.exam.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.model.ExportFormat;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.model.ResumeStep;
import ru.yurko.exam.repository.ExportFormatRepository;
import ru.yurko.exam.repository.ResumeRepository;
import ru.yurko.exam.repository.ResumeStepRepository;
import ru.yurko.exam.service.export.ResumeExporter;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExportService {
    private final ResumeRepository resumeRepo;
    private final ResumeStepRepository stepRepo;
    private final ExportFormatRepository formatRepo;
    private final Map<String, ResumeExporter> exporters;

    @Autowired
    public ExportService(List<ResumeExporter> exporterList,
                         ResumeRepository resumeRepo, ResumeStepRepository stepRepo, ExportFormatRepository formatRepo) {
        this.resumeRepo = resumeRepo;
        this.stepRepo = stepRepo;
        this.formatRepo = formatRepo;
        this.exporters = exporterList.stream()
                .collect(Collectors.toMap(ResumeExporter::getFormatName, Function.identity()));
    }

    public List<ExportFormat> getActiveFormats() {
        return formatRepo.findByIsActiveTrue();
    }

    public String getExtensionByName(String formatName) {
        ResumeExporter exporter = exporters.get(formatName.toUpperCase());
        return exporter != null ? exporter.getExtension() : "pdf";
    }

    @Transactional(readOnly = true) // 🔹 Держим сессию открытой на время выполнения метода
    public byte[] export(Long resumeId, String formatName, String username) {
        Resume resume = resumeRepo.findByIdWithUser(resumeId) // 🔹 Используем JOIN FETCH
                .orElseThrow(() -> new IllegalArgumentException("Резюме не найдено"));

        if (!resume.getUser().getUsername().equals(username)) {
            throw new SecurityException("Доступ запрещён: резюме принадлежит другому пользователю");
        }

        List<ResumeStep> steps = stepRepo.findByIsActiveTrueOrderByOrderIndexAsc();
        ResumeExporter exporter = exporters.get(formatName.toUpperCase());
        if (exporter == null) {
            throw new IllegalArgumentException("Неподдерживаемый формат: " + formatName);
        }

        return exporter.export(resume, steps);
    }
}
