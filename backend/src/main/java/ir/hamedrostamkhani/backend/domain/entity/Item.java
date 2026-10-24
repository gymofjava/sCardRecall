package ir.hamedrostamkhani.backend.domain.entity;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import ir.hamedrostamkhani.backend.domain.enums.ItemType;
import ir.hamedrostamkhani.backend.setting.domain.model.SettingValue;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "items",
        indexes = {
                @Index(name = "idx_item_owner", columnList = "owner_id"),
                @Index(name = "idx_item_parent", columnList = "parent_id"),
                @Index(name = "idx_item_owner_parent", columnList = "owner_id,parent_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20)
    private String color;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "owner_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_owner")
    )
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "parent_id",
            foreignKey = @ForeignKey(name = "fk_item_parent")
    )
    private Item parent;

    @OneToMany(
            mappedBy = "parent",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<Item> children = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemType type;

    @OneToMany(
            mappedBy = "item",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SettingValue> settingValues = new ArrayList<>();

    @OneToMany(
            mappedBy = "item",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ItemShare> shares = new ArrayList<>();
}