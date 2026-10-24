package ir.hamedrostamkhani.backend.domain.entity;


import ir.hamedrostamkhani.backend.domain.CardFieldPosition;
import ir.hamedrostamkhani.backend.domain.enums.CardFieldSide;
import ir.hamedrostamkhani.backend.domain.enums.CardFieldType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "card_fields",
        indexes = {
                @Index(name = "idx_card_field_card", columnList = "card_id"),
                @Index(name = "idx_card_field_filter", columnList = "card_id,field_key,value")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "card_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_card_field_card")
    )
    private Card card;

    @Embedded
    private CardFieldPosition position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CardFieldType type;

    @Column(name = "field_key", nullable = false, length = 100)
    private String key;

    @Column(columnDefinition = "TEXT")
    private String value;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CardFieldSide side;
}