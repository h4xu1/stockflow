package islamdin.ru.Models.Dto;

public record PublicProfileDto(
        Long id,
        String username,
        String fullName,
        String firstName,
        String lastName
) {}
