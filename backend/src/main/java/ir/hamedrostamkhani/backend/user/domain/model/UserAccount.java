package ir.hamedrostamkhani.backend.user.domain.model;

import ir.hamedrostamkhani.backend.audit.domain.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Stores authentication and authorization information for a user.
 *
 * <p>Personal profile information belongs to {@link User}, while
 * authentication-related information is intentionally kept in this entity.</p>
 */
@Entity
@Table(
        name = "user_accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_account_user",
                        columnNames = "user_id"
                ),
                @UniqueConstraint(
                        name = "uk_user_account_email",
                        columnNames = "email"
                )
                // todo: maybe we need an index on status for getting the number of users based on their status
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Defines the authorization level of this account.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * Login email address.
     */
    @Column(nullable = false, length = 320)
    private String email;

    /**
     * Password hash.
     *
     * <p>This field must never contain a plain-text password.</p>
     */
    @Column(nullable = false)
    private String password;

    /**
     * Current operational state of the account.
     *
     * <p>New accounts default to PENDING at the entity level.
     * Application services explicitly set ACTIVE when an account is
     * created directly by an authorized administrator.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AccountStatus status = AccountStatus.PENDING;

    @Column(nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    private LocalDateTime lockedAt;

    private LocalDateTime lastFailedLoginAt;

    private LocalDateTime lastLoginAt;

    @OneToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_user_account_user")
    )
    private User user;
}