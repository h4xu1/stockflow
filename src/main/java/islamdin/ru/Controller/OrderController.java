
package islamdin.ru.Controller;

import islamdin.ru.Models.Dto.OrderResponseDto;
import islamdin.ru.Models.Dto.CheckoutRequest;
import islamdin.ru.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponseDto addOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CheckoutRequest request
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return orderService.checkout(userId, request);
    }
}
