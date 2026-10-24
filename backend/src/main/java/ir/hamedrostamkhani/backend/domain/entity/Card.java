package ir.hamedrostamkhani.backend.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    private Long itemId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(
            name = "item_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_card_item")
    )
    private Item item;

    @OneToMany(
            mappedBy = "card",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<CardField> fields = new ArrayList<>();

    @OneToMany(
            mappedBy = "card",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<CardStudyState> studyStates = new ArrayList<>();

    @OneToMany(
            mappedBy = "card",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<ReviewLog> reviewLogs = new ArrayList<>();
}