package ru.yurko.exam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.yurko.exam.service.ExportService;

@Controller
@RequestMapping("/resume/{resumeId}/export")
@RequiredArgsConstructor
public class ExportController {
    private final ExportService exportService;

    @GetMapping
    public String selectFormat(@PathVariable Long resumeId, Model model) {
        model.addAttribute("resumeId", resumeId);
        model.addAttribute("formats", exportService.getActiveFormats());
        return "export";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> download(@PathVariable Long resumeId,
                                           @RequestParam String format,
                                           @AuthenticationPrincipal UserDetails user) {
        byte[] content = exportService.export(resumeId, format, user.getUsername());
        String ext = exportService.getExtensionByName(format);
        String filename = "resume_" + resumeId + "." + ext;
        MediaType mediaType = ext.equals("pdf") ? MediaType.APPLICATION_PDF
                : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .body(content);
    }
}