package ru.yurko.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yurko.exam.model.ResumeAnswer;
import java.util.List;
import java.util.Optional;

public interface ResumeAnswerRepository extends JpaRepository<ResumeAnswer, Long> {
    List<ResumeAnswer> findByResumeId(Long resumeId);
    Optional<ResumeAnswer> findByResumeIdAndFieldId(Long resumeId, Long fieldId);
}
