package ir.hamedrostamkhani.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class CardFieldPosition {

    @Column(name = "position_x", nullable = false, precision = 12, scale = 6)
    private BigDecimal x;

    @Column(name = "position_y", nullable = false, precision = 12, scale = 6)
    private BigDecimal y;

    @Column(name = "field_width", nullable = false, precision = 12, scale = 6)
    private BigDecimal width;

    @Column(name = "field_height", nullable = false, precision = 12, scale = 6)
    private BigDecimal height;
}