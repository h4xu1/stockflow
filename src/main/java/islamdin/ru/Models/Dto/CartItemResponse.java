package islamdin.ru.Models.Dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long productId,
        Long variantId,
        String size,
        String numericSize,
        String color,
        String productName,
        BigDecimal price,
        int quantity,
        BigDecimal subtotal
) {}
