package ru.yurko.exam.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "resume_fields")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResumeField {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType fieldType;

    @Column(nullable = false)
    @Builder.Default
    private Boolean required = false;

    private String placeholder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private ResumeStep step;
}
