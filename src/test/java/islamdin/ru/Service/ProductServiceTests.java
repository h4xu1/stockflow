package islamdin.ru.Service;

import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.CartItemRepository;
import islamdin.ru.Repository.OrderItemRepository;
import islamdin.ru.Repository.ProductsRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTests {

    private final ProductsRepository productsRepository = mock(ProductsRepository.class);
    private final FavoriteRepository favoriteRepository = mock(FavoriteRepository.class);
    private final CartItemRepository cartItemRepository = mock(CartItemRepository.class);
    private final OrderItemRepository orderItemRepository = mock(OrderItemRepository.class);
    private final ProductService productService = new ProductService(
            productsRepository,
            favoriteRepository,
            cartItemRepository,
            orderItemRepository
    );

    @Test
    void deletingProductRemovesItsFavoritesAndCartItemsBeforeDeletingProduct() {
        when(productsRepository.existsById(23L)).thenReturn(true);
        when(orderItemRepository.existsByProductId(23L)).thenReturn(false);

        productService.deleteProduct(23L);

        InOrder order = inOrder(
                productsRepository,
                orderItemRepository,
                favoriteRepository,
                cartItemRepository
        );
        order.verify(productsRepository).existsById(23L);
        order.verify(orderItemRepository).existsByProductId(23L);
        order.verify(favoriteRepository).deleteAllByProductId(23L);
        order.verify(cartItemRepository).deleteAllByProductId(23L);
        order.verify(productsRepository).deleteById(23L);
    }

    @Test
    void productInOrderCannotBeDeletedAndRelatedRowsStayUntouched() {
        when(productsRepository.existsById(23L)).thenReturn(true);
        when(orderItemRepository.existsByProductId(23L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.deleteProduct(23L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(favoriteRepository, never()).deleteAllByProductId(23L);
        verify(cartItemRepository, never()).deleteAllByProductId(23L);
        verify(productsRepository, never()).deleteById(23L);
    }

    @Test
    void deletingMissingProductDoesNotChangeRelatedRows() {
        when(productsRepository.existsById(23L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(23L));

        verify(orderItemRepository, never()).existsByProductId(23L);
        verify(favoriteRepository, never()).deleteAllByProductId(23L);
        verify(cartItemRepository, never()).deleteAllByProductId(23L);
        verify(productsRepository, never()).deleteById(23L);
    }
}
