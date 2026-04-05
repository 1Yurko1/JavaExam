package ru.yurko.exam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.repository.ResumeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserResumeService {
    private final ResumeRepository resumeRepo;

    public List<Resume> getUserResumes(String username) {
        // Этот метод уже использует JOIN FETCH через репозиторий
        return resumeRepo.findByUserUsernameOrderByCreatedAtDesc(username);
    }

    public Resume findByIdAndCheck(Long resumeId, String username) {
        return resumeRepo.findByIdAndUserUsername(resumeId, username)
                .orElseThrow(() -> new IllegalArgumentException("Резюме не найдено или доступ запрещён"));
    }

    @Transactional
    public void deleteResume(Long resumeId, String username) {
        Resume resume = findByIdAndCheck(resumeId, username);
        resumeRepo.delete(resume);
    }
}
