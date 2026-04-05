package ru.yurko.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yurko.exam.model.ResumeField;
import java.util.List;

public interface ResumeFieldRepository extends JpaRepository<ResumeField, Long> {
    List<ResumeField> findByStepIdOrderByFieldType(Long stepId);
    List<ResumeField> findByStep_IdOrderByFieldTypeAsc(Long stepId);
}
