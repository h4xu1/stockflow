package islamdin.ru.Service;

import islamdin.ru.Models.Category;
import islamdin.ru.Models.Dto.FavoriteProductDto;
import islamdin.ru.Models.Favorite;
import islamdin.ru.Models.Product;
import islamdin.ru.Models.User;
import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FavoriteServiceTests {

    private final FavoriteRepository favoriteRepository = mock(FavoriteRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ProductService productService = mock(ProductService.class);
    private final FavoriteService favoriteService =
            new FavoriteService(favoriteRepository, userRepository, productService);

    @Test
    void getFavoritesMapsProductsToResponseDtosForRequestedUser() {
        User user = user(7L);
        Product product = product(23L);
        Favorite favorite = favorite(user, product);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(favoriteRepository.findAllByUserId(7L)).thenReturn(List.of(favorite));

        List<FavoriteProductDto> result = favoriteService.getFavorites(7L);

        assertEquals(1, result.size());
        assertEquals(FavoriteProductDto.from(product), result.get(0));
    }

    @Test
    void addFavoriteSavesProductForCurrentUserAndReturnsUpdatedList() {
        User user = user(7L);
        Product product = product(23L);
        Favorite favorite = favorite(user, product);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(productService.getProductById(23L)).thenReturn(product);
        when(favoriteRepository.existsByUserIdAndProductId(7L, 23L)).thenReturn(false);
        when(favoriteRepository.findAllByUserId(7L)).thenReturn(List.of(favorite));

        List<FavoriteProductDto> result = favoriteService.addFavorite(7L, 23L);

        verify(favoriteRepository).save(argThat(saved ->
                saved.getUser() == user && saved.getProduct() == product));
        assertEquals(1, result.size());
        assertEquals(FavoriteProductDto.from(product), result.get(0));
    }

    @Test
    void addingExistingFavoriteDoesNotCreateDuplicate() {
        User user = user(7L);
        Product product = product(23L);
        Favorite favorite = favorite(user, product);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(productService.getProductById(23L)).thenReturn(product);
        when(favoriteRepository.existsByUserIdAndProductId(7L, 23L)).thenReturn(true);
        when(favoriteRepository.findAllByUserId(7L)).thenReturn(List.of(favorite));

        favoriteService.addFavorite(7L, 23L);

        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    void removeFavoriteDeletesOnlyForCurrentUserAndReturnsUpdatedList() {
        User user = user(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(favoriteRepository.findAllByUserId(7L)).thenReturn(List.of());

        List<FavoriteProductDto> result = favoriteService.removeFavorite(7L, 23L);

        verify(favoriteRepository).deleteByUserIdAndProductId(7L, 23L);
        assertEquals(List.of(), result);
    }

    @Test
    void missingUserReturnsNotFound() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> favoriteService.getFavorites(7L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private static Product product(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Свитер");
        product.setDescription("Тёплый свитер");
        product.setPrice(new BigDecimal("2490.00"));
        product.setSize("M");
        product.setImageUrl("/uploads/sweater.jpg");
        product.setQuantity(4);
        Category category = new Category();
        category.setId(3L);
        category.setName("Верх");
        product.setCategory(category);
        return product;
    }

    private static Favorite favorite(User user, Product product) {
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduct(product);
        return favorite;
    }
}
