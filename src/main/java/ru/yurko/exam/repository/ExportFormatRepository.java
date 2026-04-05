package ru.yurko.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yurko.exam.model.ExportFormat;
import java.util.List;

public interface ExportFormatRepository extends JpaRepository<ExportFormat, Long> {
    List<ExportFormat> findByIsActiveTrue();
    boolean existsByName(String name);
}
