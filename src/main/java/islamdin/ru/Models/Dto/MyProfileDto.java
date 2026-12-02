package islamdin.ru.Models.Dto;

public record MyProfileDto(
        Long id,
        String username,
        String email,
        String fullName,
        String firstName,
        String lastName,
        String phone
) {}
