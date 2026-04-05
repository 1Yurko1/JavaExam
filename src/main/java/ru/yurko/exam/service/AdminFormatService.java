package ru.yurko.exam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.model.ExportFormat;
import ru.yurko.exam.repository.ExportFormatRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminFormatService {
    private final ExportFormatRepository formatRepo;

    public List<ExportFormat> getAll() { return formatRepo.findAll(); }

    @Transactional
    public ExportFormat create(ExportFormat format) {
        if (formatRepo.existsByName(format.getName())) {
            throw new IllegalArgumentException("Формат с таким именем уже существует");
        }
        return formatRepo.save(format);
    }

    @Transactional
    public void toggleActive(Long id) {
        ExportFormat f = formatRepo.findById(id).orElseThrow();
        f.setIsActive(!f.getIsActive());
        formatRepo.save(f);
    }
}
