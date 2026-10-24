package ir.hamedrostamkhani.backend.domain.entity;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "study_algorithms",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_study_algorithm_key_version",
                        columnNames = {"algorithm_key", "version"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyAlgorithm extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // A name that we can use it in App (something like an ID)
    @Column(name = "algorithm_key", nullable = false, length = 100)
    private String key;

    // displayable name (it can be changed)
    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @OneToMany(
            mappedBy = "algorithm",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<CardStudyState> studyStates = new ArrayList<>();

    @OneToMany(
            mappedBy = "algorithm",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ReviewLog> reviewLogs = new ArrayList<>();
}