package ru.yurko.exam.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "resume_answers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResumeAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_id", nullable = false)
    private ResumeField field;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String value;
}
