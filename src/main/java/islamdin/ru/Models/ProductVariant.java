package islamdin.ru.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "product_variants", uniqueConstraints = @UniqueConstraint(name = "uk_product_variant_size_color", columnNames = {"product_id", "size", "color"}))
@Getter
@Setter
@NoArgsConstructor
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String size;

    @Column(name = "numeric_size", length = 20)
    private String numericSize;

    @Column(length = 50)
    private String color;

    @Min(0)
    @Column(nullable = false)
    private int stock;

    @Column(precision = 19, scale = 2)
    private BigDecimal price;
}
