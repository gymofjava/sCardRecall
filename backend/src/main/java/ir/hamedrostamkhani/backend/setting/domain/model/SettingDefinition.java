package ir.hamedrostamkhani.backend.setting.domain.model;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "setting_definitions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_setting_definition_key", columnNames = "setting_key")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingDefinition extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "setting_key", nullable = false, length = 100)
    private String key;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettingDataType dataType;

    @Column(columnDefinition = "TEXT")
    private String dataDefault;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettingScope scope;

    @OneToMany(
            mappedBy = "settingDefinition",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SettingValue> values = new ArrayList<>();
}