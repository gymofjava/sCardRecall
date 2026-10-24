package ir.hamedrostamkhani.backend.setting.domain.model;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import ir.hamedrostamkhani.backend.domain.entity.Item;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "setting_values",
        indexes = {
                @Index(
                        name = "idx_setting_value_setting_definition",
                        columnList = "setting_definition_id"
                ),
                @Index(
                        name = "idx_setting_value_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_setting_value_item",
                        columnList = "item_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingValue extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "setting_definition_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_setting_value_definition")
    )
    private SettingDefinition settingDefinition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            foreignKey = @ForeignKey(name = "fk_setting_value_user")
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "item_id",
            foreignKey = @ForeignKey(name = "fk_setting_value_item")
    )
    private Item item;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String value;
}