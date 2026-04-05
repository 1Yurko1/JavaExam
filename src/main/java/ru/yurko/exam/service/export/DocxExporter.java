package ru.yurko.exam.service.export;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;
import ru.yurko.exam.model.Resume;
import ru.yurko.exam.model.ResumeAnswer;
import ru.yurko.exam.model.ResumeField;
import ru.yurko.exam.model.ResumeStep;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DocxExporter implements ResumeExporter {

    @Override
    public byte[] export(Resume resume, List<ResumeStep> steps) {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Map<Long, String> answers = resume.getAnswers().stream()
                    .collect(Collectors.toMap(a -> a.getField().getId(), ResumeAnswer::getValue, (a,b) -> b));

            for (ResumeStep step : steps) {
                XWPFParagraph title = doc.createParagraph();
                XWPFRun titleRun = title.createRun();
                titleRun.setBold(true);
                titleRun.setFontSize(14);
                titleRun.setText(step.getTitle());

                for (ResumeField field : step.getFields()) {
                    String val = answers.getOrDefault(field.getId(), "—");
                    XWPFParagraph p = doc.createParagraph();
                    XWPFRun r = p.createRun();
                    r.setText(field.getLabel() + ": " + val);
                }
            }
            doc.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка генерации DOCX", e);
        }
    }

    @Override public String getFormatName() { return "DOCX"; }
    @Override public String getExtension() { return "docx"; }
}
