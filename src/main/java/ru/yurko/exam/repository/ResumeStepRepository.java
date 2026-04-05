package ru.yurko.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yurko.exam.model.ResumeStep;
import java.util.List;

public interface ResumeStepRepository extends JpaRepository<ResumeStep, Long> {
    List<ResumeStep> findByIsActiveTrueOrderByOrderIndexAsc();
}
