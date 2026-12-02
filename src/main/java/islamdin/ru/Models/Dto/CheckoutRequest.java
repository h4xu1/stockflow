package islamdin.ru.Models.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank @Size(max = 80) String recipientFirstName,
        @NotBlank @Size(max = 80) String recipientLastName,
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 500) String deliveryAddress,
        @Size(max = 2000) String comment
) {}
