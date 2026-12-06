package islamdin.ru.Models.Dto;

import islamdin.ru.Models.Category;
import islamdin.ru.Models.Product;

import java.math.BigDecimal;

public record FavoriteProductDto(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String size,
        CategoryDto category,
        String imageUrl,
        int quantity
) {

    public static FavoriteProductDto from(Product product) {
        Category category = product.getCategory();
        CategoryDto categoryDto = category == null
                ? null
                : new CategoryDto(category.getId(), category.getName());

        return new FavoriteProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getSize(),
                categoryDto,
                product.getImageUrl(),
                product.getQuantity()
        );
    }

    public record CategoryDto(Long id, String name) {}
}
