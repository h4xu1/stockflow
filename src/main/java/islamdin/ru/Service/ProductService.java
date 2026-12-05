package islamdin.ru.Service;

import islamdin.ru.Models.Product;
import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.ProductsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductsRepository productsRepository;
    private final FavoriteRepository favoriteRepository;

    public ProductService(ProductsRepository productsRepository, FavoriteRepository favoriteRepository) {
        this.productsRepository = productsRepository;
        this.favoriteRepository = favoriteRepository;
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

        return productsRepository.save(existing);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productsRepository.existsById(id)) {
            throw new ProductNotFoundException("Товар с id " + id + " не найден");
        }
        favoriteRepository.deleteAllByProductId(id);
        productsRepository.deleteById(id);
    }

    public List<Product> searchByName(String name) {
        return productsRepository.findAllByNameContainingIgnoreCase(name);
    }

    public List<Product> getByCategory(String category) {
        return productsRepository.findAllByCategory_NameIgnoreCase(category);
    }
}
