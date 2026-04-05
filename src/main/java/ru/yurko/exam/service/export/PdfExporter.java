package ru.yurko.exam.service.export;

import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.model.ResumeAnswer;
import ru.yurko.exam.model.ResumeField;
import ru.yurko.exam.model.ResumeStep;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PdfExporter implements ResumeExporter {

    @Override
    public byte[] export(Resume resume, List<ResumeStep> steps) {

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             PDDocument document = new PDDocument()) {

            PDType0Font font = PDType0Font.load(document, new File("src/main/resources/fonts/DejaVuSans.ttf"));
            PDType0Font fontBold = PDType0Font.load(document, new File("src/main/resources/fonts/DejaVuSans-Bold.ttf"));

            PDPage page = new PDPage();
            document.addPage(page);

            Map<Long, String> answers = resume.getAnswers().stream()
                    .collect(Collectors.toMap(a -> a.getField().getId(),
                            ResumeAnswer::getValue, (a, b) -> b));

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Заголовок
                contentStream.beginText();
                contentStream.setFont(fontBold, 18);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Резюме #" + resume.getId());
                contentStream.endText();

                float yPosition = 700;
                float lineHeight = 20;

                // Шаги и поля
                for (ResumeStep step : steps) {
                    // Заголовок шага
                    contentStream.beginText();
                    contentStream.setFont(font, 12);
                    contentStream.newLineAtOffset(50, yPosition);
                    contentStream.showText(step.getTitle());
                    contentStream.endText();

                    yPosition -= lineHeight;

                    // Поля шага
                    contentStream.beginText();
                    contentStream.setFont(font, 10);
                    contentStream.newLineAtOffset(50, yPosition);

                    for (ResumeField field : step.getFields()) {
                        String val = answers.getOrDefault(field.getId(), "—");
                        contentStream.showText(field.getLabel() + ": " + val);
                        yPosition -= 15;
                        contentStream.newLineAtOffset(0, -15);
                    }
                    contentStream.endText();

                    yPosition -= 10;
                }
            }

            document.save(baos);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Ошибка генерации PDF", e);
        }
    }

    @Override
    public String getFormatName() {
        return "PDF";
    }

    @Override
    public String getExtension() {
        return "pdf";
    }
}
