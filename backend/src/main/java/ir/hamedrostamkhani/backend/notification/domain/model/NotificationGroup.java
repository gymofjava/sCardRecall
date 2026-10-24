package ir.hamedrostamkhani.backend.notification.domain.model;

import ir.hamedrostamkhani.backend.audit.domain.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "notification_groups",
    indexes = {
        @Index(
            name = "idx_notification_group_user",
            columnList = "user_id"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_notification_group_key",
            columnNames = "group_key"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class NotificationGroup extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private NotificationType type;

    @Column(name = "group_key", nullable = false, length = 300)
    private String groupKey;
}