package islamdin.ru.Models.Dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long productId,
        String productName,
        String imageUrl,
        BigDecimal price,
        int quantity,
        BigDecimal subtotal
) {}
