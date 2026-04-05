package ru.yurko.exam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yurko.exam.model.ResumeStep;
import ru.yurko.exam.repository.ResumeStepRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStepService {
    private final ResumeStepRepository stepRepo;

    public List<ResumeStep> getAllSteps() {
        return stepRepo.findByIsActiveTrueOrderByOrderIndexAsc();
    }

    @Transactional
    public ResumeStep create(ResumeStep step) {
        int maxOrder = stepRepo.findAll().stream().mapToInt(ResumeStep::getOrderIndex).max().orElse(-1);
        step.setOrderIndex(maxOrder + 1);
        step.setIsActive(true);
        return stepRepo.save(step);
    }

    @Transactional
    public ResumeStep update(Long id, ResumeStep updated) {
        ResumeStep existing = stepRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Шаг не найден"));
        existing.setTitle(updated.getTitle());
        existing.setIsActive(updated.getIsActive());
        return stepRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        stepRepo.deleteById(id);
    }

    @Transactional
    public void moveStep(Long id, boolean up) {
        List<ResumeStep> steps = stepRepo.findByIsActiveTrueOrderByOrderIndexAsc();
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getId().equals(id)) {
                int target = up ? i - 1 : i + 1;
                if (target >= 0 && target < steps.size()) {
                    int temp = steps.get(i).getOrderIndex();
                    steps.get(i).setOrderIndex(steps.get(target).getOrderIndex());
                    steps.get(target).setOrderIndex(temp);
                    stepRepo.saveAll(steps);
                }
                break;
            }
        }
    }
}
