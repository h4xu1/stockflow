package islamdin.ru.Service;

import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.ProductsRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTests {

    private final ProductsRepository productsRepository = mock(ProductsRepository.class);
    private final FavoriteRepository favoriteRepository = mock(FavoriteRepository.class);
    private final ProductService productService = new ProductService(productsRepository, favoriteRepository);

    @Test
    void deletingProductRemovesItsFavoritesBeforeDeletingProduct() {
        when(productsRepository.existsById(23L)).thenReturn(true);

        productService.deleteProduct(23L);

        InOrder order = inOrder(favoriteRepository, productsRepository);
        order.verify(favoriteRepository).deleteAllByProductId(23L);
        order.verify(productsRepository).deleteById(23L);
    }

    @Test
    void deletingMissingProductDoesNotChangeFavorites() {
        when(productsRepository.existsById(23L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(23L));

        verify(favoriteRepository, never()).deleteAllByProductId(23L);
        verify(productsRepository, never()).deleteById(23L);
    }
}
