package ir.hamedrostamkhani.backend.user.domain.model;

import ir.hamedrostamkhani.backend.audit.domain.model.SoftDeletableEntity;
import ir.hamedrostamkhani.backend.domain.entity.*;
import ir.hamedrostamkhani.backend.setting.domain.model.SettingValue;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    private String avatar;

    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private UserAccount account;

    @OneToMany(
            mappedBy = "owner",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<Item> items = new ArrayList<>();

    @OneToMany(
            mappedBy = "owner",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ItemShare> shares = new ArrayList<>();

    @OneToMany(
            mappedBy = "recipient",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ItemShare> receivedShares = new ArrayList<>();

    @OneToMany(
            mappedBy = "user",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SettingValue> settingValues = new ArrayList<>();

    @OneToMany(
            mappedBy = "user",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<CardStudyState> studyStates = new ArrayList<>();

    @OneToMany(
            mappedBy = "user",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ReviewLog> reviewLogs = new ArrayList<>();
}