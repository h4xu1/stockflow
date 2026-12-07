package islamdin.ru.Service;

import islamdin.ru.Models.Product;
import islamdin.ru.Repository.CartItemRepository;
import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.OrderItemRepository;
import islamdin.ru.Repository.ProductsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductsRepository productsRepository;
    private final FavoriteRepository favoriteRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(
            ProductsRepository productsRepository,
            FavoriteRepository favoriteRepository,
            CartItemRepository cartItemRepository,
            OrderItemRepository orderItemRepository
    ) {
        this.productsRepository = productsRepository;
        this.favoriteRepository = favoriteRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }
    public List<Product> getProductByNameAndSize(String name, String size) {
        return productsRepository.findByNameAndSizeIgnoreCase(name, size);
    }
    public List<Product> getAllProducts() {
        return productsRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productsRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Товар с id " + id + " не найден"));
    }

    public Product addProduct(Product product) {
        return productsRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);

        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setCategory(updatedProduct.getCategory());
        existing.setQuantity(updatedProduct.getQuantity());
        existing.setSize(updatedProduct.getSize());
        existing.setComposition(updatedProduct.getComposition());

        return productsRepository.save(existing);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productsRepository.existsById(id)) {
            throw new ProductNotFoundException("Товар с id " + id + " не найден");
        }
        if (orderItemRepository.existsByProductId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Нельзя удалить товар, который уже есть в оформленном заказе"
            );
        }
        favoriteRepository.deleteAllByProductId(id);
        cartItemRepository.deleteAllByProductId(id);
        productsRepository.deleteById(id);
    }

    public List<Product> searchByName(String name) {
        return productsRepository.findAllByNameContainingIgnoreCase(name);
    }

    public List<Product> getByCategory(String category) {
        return productsRepository.findAllByCategory_NameIgnoreCase(category);
    }
}
