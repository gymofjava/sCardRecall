package ir.hamedrostamkhani.backend.domain.entity;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import ir.hamedrostamkhani.backend.domain.enums.ItemShareStatus;
import ir.hamedrostamkhani.backend.domain.enums.SharePermission;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "item_shares",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_item_share_owner_recipient_item",
                        columnNames = {"owner_id", "recipient_id", "item_id"}
                )
        },
        indexes = {
                @Index(name = "idx_item_share_recipient", columnList = "recipient_id"),
                @Index(name = "idx_item_share_item", columnList = "item_id"),
                @Index(name = "idx_item_share_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemShare extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "owner_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_share_owner")
    )
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "recipient_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_share_recipient")
    )
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "item_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_share_item")
    )
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ItemShareStatus status = ItemShareStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SharePermission permission = SharePermission.READ;
}