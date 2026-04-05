package ru.yurko.exam.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.yurko.exam.model.*;
import ru.yurko.exam.repository.*;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final ExportFormatRepository formatRepo;
    private final ResumeStepRepository stepRepo;
    private final ResumeFieldRepository fieldRepo;

    @Override
    public void run(String... args) {
        if (formatRepo.count() == 0) {
            formatRepo.save(ExportFormat.builder().name("PDF").extension("pdf").isActive(true).build());
            formatRepo.save(ExportFormat.builder().name("DOCX").extension("docx").isActive(true).build());
        }
        if (stepRepo.count() == 0) {
            ResumeStep personal = stepRepo.save(
                    ResumeStep.builder()
                    .title("Личные данные")
                    .orderIndex(0)
                    .isActive(true)
                    .build()
            );
            fieldRepo.save(ResumeField.builder()
                    .label("ФИО")
                    .fieldType(FieldType.TEXT)
                    .required(true)
                    .placeholder("Иванов Иван Иванович")
                    .step(personal)
                    .build()
            );
            fieldRepo.save(ResumeField.builder()
                    .label("Email")
                    .fieldType(FieldType.EMAIL)
                    .required(true)
                    .placeholder("mail@example.com")
                    .step(personal)
                    .build()
            );

            ResumeStep experience = stepRepo.save(
                    ResumeStep.builder()
                            .title("Опыт работы")
                            .orderIndex(1)
                            .isActive(true)
                            .build()
            );
            fieldRepo.save(ResumeField.builder()
                    .label("Последнее место работы")
                    .fieldType(FieldType.TEXT)
                    .required(false)
                    .placeholder("ООО Компания")
                    .step(experience)
                    .build()
            );
            fieldRepo.save(ResumeField.builder()
                    .label("Должность")
                    .fieldType(FieldType.TEXT)
                    .required(false)
                    .placeholder("Разработчик")
                    .step(experience)
                    .build()
            );

            System.out.println("✅ Демо-данные созданы: 2 шага, 4 поля");
        }
    }
}
