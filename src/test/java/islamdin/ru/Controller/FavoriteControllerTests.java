package islamdin.ru.Controller;

import islamdin.ru.Models.Dto.FavoriteProductDto;
import islamdin.ru.Security.SecurityConfig;
import islamdin.ru.Service.FavoriteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FavoriteController.class)
@Import(SecurityConfig.class)
class FavoriteControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FavoriteService favoriteService;

    @Test
    void favoritesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getFavoritesUsesAuthenticatedUserFromJwt() throws Exception {
        when(favoriteService.getFavorites(17L)).thenReturn(List.of(product(23L, "Свитер")));

        mockMvc.perform(get("/api/favorites").with(jwt().jwt(token -> token.subject("17"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(23))
                .andExpect(jsonPath("$[0].name").value("Свитер"))
                .andExpect(jsonPath("$[0].description").value("Тёплый свитер"))
                .andExpect(jsonPath("$[0].price").value(2490.0))
                .andExpect(jsonPath("$[0].size").value("M"))
                .andExpect(jsonPath("$[0].category.id").value(3))
                .andExpect(jsonPath("$[0].category.name").value("Верх"))
                .andExpect(jsonPath("$[0].imageUrl").value("/uploads/sweater.jpg"))
                .andExpect(jsonPath("$[0].quantity").value(4));

        verify(favoriteService).getFavorites(17L);
    }

    @Test
    void addFavoriteUsesAuthenticatedUserAndProductId() throws Exception {
        when(favoriteService.addFavorite(17L, 23L)).thenReturn(List.of(product(23L, "Свитер")));

        mockMvc.perform(post("/api/favorites/23").with(jwt().jwt(token -> token.subject("17"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(23))
                .andExpect(jsonPath("$[0].name").value("Свитер"))
                .andExpect(jsonPath("$[0].description").value("Тёплый свитер"))
                .andExpect(jsonPath("$[0].price").value(2490.0))
                .andExpect(jsonPath("$[0].size").value("M"))
                .andExpect(jsonPath("$[0].category.id").value(3))
                .andExpect(jsonPath("$[0].category.name").value("Верх"))
                .andExpect(jsonPath("$[0].imageUrl").value("/uploads/sweater.jpg"))
                .andExpect(jsonPath("$[0].quantity").value(4));

        verify(favoriteService).addFavorite(17L, 23L);
    }

    @Test
    void removeFavoriteUsesAuthenticatedUserAndProductId() throws Exception {
        when(favoriteService.removeFavorite(17L, 23L)).thenReturn(List.of());

        mockMvc.perform(delete("/api/favorites/23").with(jwt().jwt(token -> token.subject("17"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(favoriteService).removeFavorite(17L, 23L);
    }

    private static FavoriteProductDto product(Long id, String name) {
        return new FavoriteProductDto(
                id,
                name,
                "Тёплый свитер",
                new BigDecimal("2490.00"),
                "M",
                new FavoriteProductDto.CategoryDto(3L, "Верх"),
                "/uploads/sweater.jpg",
                4
        );
    }
}
