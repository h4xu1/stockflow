package islamdin.ru.Controller;

import islamdin.ru.Models.Dto.FavoriteProductDto;
import islamdin.ru.Service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public List<FavoriteProductDto> getFavorites(@AuthenticationPrincipal Jwt jwt) {
        return favoriteService.getFavorites(currentUserId(jwt));
    }

    @PostMapping("/{productId}")
    public List<FavoriteProductDto> addFavorite(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId
    ) {
        return favoriteService.addFavorite(currentUserId(jwt), productId);
    }

    @DeleteMapping("/{productId}")
    public List<FavoriteProductDto> removeFavorite(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId
    ) {
        return favoriteService.removeFavorite(currentUserId(jwt), productId);
    }

    private Long currentUserId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
