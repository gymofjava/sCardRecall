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
        name = "review_logs",
        indexes = {
                @Index(name = "idx_review_log_user", columnList = "user_id"),
                @Index(name = "idx_review_log_card", columnList = "card_id"),
                @Index(name = "idx_review_log_reviewed_at", columnList = "reviewed_at"),
                @Index(name = "idx_review_log_algorithm", columnList = "algorithm_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_review_log_user")
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "card_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_review_log_card")
    )
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "algorithm_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_review_log_algorithm")
    )
    private StudyAlgorithm algorithm;

    @Column(nullable = false)
    private Instant reviewedAt;

    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String response;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> previousState;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> resultState;

    private Long duration;
}