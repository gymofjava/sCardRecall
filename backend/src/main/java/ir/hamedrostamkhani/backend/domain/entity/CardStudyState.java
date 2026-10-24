package ir.hamedrostamkhani.backend.domain.entity;

import ir.hamedrostamkhani.backend.user.domain.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(
        name = "card_study_states",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_card_study_state_user_card_algorithm",
                        columnNames = {"user_id", "card_id", "algorithm_id"}
                )
        },
        indexes = {
                @Index(name = "idx_study_state_user", columnList = "user_id"),
                @Index(name = "idx_study_state_card", columnList = "card_id"),
                @Index(name = "idx_study_state_due_at", columnList = "due_at")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardStudyState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_study_state_user")
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "card_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_study_state_card")
    )
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "algorithm_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_study_state_algorithm")
    )
    private StudyAlgorithm algorithm;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> state;

    private Instant dueAt;

    private Instant lastReviewedAt;
}