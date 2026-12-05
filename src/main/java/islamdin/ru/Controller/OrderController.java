
package islamdin.ru.Controller;

import islamdin.ru.Models.Dto.OrderResponseDto;
import islamdin.ru.Models.Dto.CheckoutRequest;
import islamdin.ru.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/my")
    public List<OrderResponseDto> myOrders(@AuthenticationPrincipal Jwt jwt) {
        return orderService.findAllByUserId(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{id}")
    public OrderResponseDto myOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        return orderService.findByIdForUser(Long.valueOf(jwt.getSubject()), id);
    }
}
