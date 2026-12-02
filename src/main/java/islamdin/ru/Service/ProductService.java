package islamdin.ru.Service;

import islamdin.ru.Models.Product;
import islamdin.ru.Repository.ProductsRepository;
import islamdin.ru.Repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductsRepository productsRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductsRepository productsRepository, CategoryRepository categoryRepository) {
        this.productsRepository = productsRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> getAllProducts() {
        return productsRepository.findAll().stream().filter(this::isPubliclyActive).toList();
    }

    public Product getProductById(Long id) {
        Product product = productsRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Товар с id " + id + " не найден"));
        if (!isPubliclyActive(product)) throw new ProductNotFoundException("Товар с id " + id + " не найден");
        return product;
    }

    public Product addProduct(Product product) {
        attachCategory(product);
        if (product.getCategoryRef() != null) product.setCategory(product.getCategoryRef().getName());
        if (product.getVariants() != null) product.getVariants().forEach(v -> {
            v.setProduct(product);
            if (v.getNumericSize() == null || v.getNumericSize().isBlank())
                v.setNumericSize(numericSizeFor(v.getSize()));
        });
        if (product.getImages() != null) product.getImages().forEach(image -> image.setProduct(product));
        if (product.getActive() == null) product.setActive(true);
        return productsRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);

        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setCategory(updatedProduct.getCategory());
        existing.setCategoryRef(resolveCategory(updatedProduct));
        if (existing.getCategoryRef() != null) existing.setCategory(existing.getCategoryRef().getName());
        existing.setQuantity(updatedProduct.getQuantity());
        existing.setVariants(updatedProduct.getVariants());
        existing.setImages(updatedProduct.getImages());
        existing.setActive(updatedProduct.getActive() == null ? existing.getActive() : updatedProduct.getActive());
        existing.getVariants().forEach(v -> {
            if (v.getNumericSize() == null || v.getNumericSize().isBlank())
                v.setNumericSize(numericSizeFor(v.getSize()));
        });

        return productsRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        if (!productsRepository.existsById(id)) {
            throw new ProductNotFoundException("Товар с id " + id + " не найден");
        }
        productsRepository.deleteById(id);
    }

    public List<Product> searchByName(String name) {
        return productsRepository.findAllByNameContainingIgnoreCase(name).stream().filter(this::isPubliclyActive).toList();
    }

    public List<Product> getByCategory(String category) {
        List<Product> normalized = productsRepository.findAllByCategoryRefNameIgnoreCase(category);
        List<Product> matching = normalized.isEmpty() ? productsRepository.findAllByCategoryIgnoreCase(category) : normalized;
        return matching.stream().filter(this::isPubliclyActive).toList();
    }

    private boolean isPubliclyActive(Product product) { return !Boolean.FALSE.equals(product.getActive()); }

    private void attachCategory(Product product) { product.setCategoryRef(resolveCategory(product)); }

    private islamdin.ru.Models.Category resolveCategory(Product product) {
        if (product.getCategoryRef() != null && product.getCategoryRef().getId() != null) {
            return categoryRepository.findById(product.getCategoryRef().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        }
        if (product.getCategory() != null) {
            return categoryRepository.findByNameIgnoreCase(product.getCategory().trim()).orElse(null);
        }
        return null;
    }

    private String numericSizeFor(String size) {
        if (size == null) return null;
        return switch (size.trim().toUpperCase()) {
            case "XXS" -> "40/42";
            case "XS" -> "42/44";
            case "S" -> "44/46";
            case "M" -> "46/48";
            case "L" -> "48/50";
            case "XL" -> "50/52";
            case "XXL", "2XL" -> "52/54";
            case "XXXL", "3XL" -> "54/56";
            default -> size;
        };
    }
}
