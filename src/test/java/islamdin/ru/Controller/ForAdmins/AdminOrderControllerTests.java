package islamdin.ru.Controller.ForAdmins;

import islamdin.ru.Models.Dto.OrderResponseDto;
import islamdin.ru.Models.OrderStatus;
import islamdin.ru.Security.SecurityConfig;
import islamdin.ru.Service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminOrderController.class)
@Import(SecurityConfig.class)
class AdminOrderControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void adminCanUpdateOrderStatus() throws Exception {
        OrderResponseDto updatedOrder = new OrderResponseDto(
                42L,
                17L,
                "customer",
                "customer@example.com",
                "Test address",
                LocalDateTime.parse("2026-12-05T20:00:00"),
                OrderStatus.PAID,
                BigDecimal.TEN,
                List.of()
        );
        when(orderService.updateStatus(42L, OrderStatus.PAID)).thenReturn(updatedOrder);

        mockMvc.perform(put("/api/admin/orders/42/status")
                        .param("status", "PAID")
                        .with(jwt()
                                .jwt(token -> token.subject("17"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.status").value("PAID"));

        verify(orderService).updateStatus(42L, OrderStatus.PAID);
    }

    @Test
    void regularUserCannotUpdateOrderStatus() throws Exception {
        mockMvc.perform(put("/api/admin/orders/42/status")
                        .param("status", "PAID")
                        .with(jwt()
                                .jwt(token -> token.subject("17"))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(orderService);
    }
}
