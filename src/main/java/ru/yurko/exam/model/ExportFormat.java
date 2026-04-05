package ru.yurko.exam.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "export_formats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExportFormat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name; // PDF, DOCX

    @Column(nullable = false)
    private String extension; // pdf, docx

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
