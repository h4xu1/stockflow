package islamdin.ru.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_name", nullable = false)
    private String name;
    @Column(name = "product_disc", nullable = false)
    private String description;
    @Column(name = "product_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal price;
    @Column(name = "category",nullable = false)
    private String category;

    // Нормализованная категория. Старое текстовое поле сохраняется для совместимости.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category categoryRef;

    @Column(name = "product_quantity",nullable = false)
    private int quantity;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<ProductImage> images = new ArrayList<>();

    // Null denotes a row created before this field existed; public endpoints treat it as active.
    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (active == null) active = true;
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public void setVariants(List<ProductVariant> variants) {
        this.variants.clear();
        if (variants != null) {
            variants.forEach(variant -> {
                variant.setProduct(this);
                this.variants.add(variant);
            });
        }
    }

    public void setImages(List<ProductImage> images) {
        this.images.clear();
        if (images != null) images.forEach(image -> {
            image.setProduct(this);
            this.images.add(image);
        });
    }

}

