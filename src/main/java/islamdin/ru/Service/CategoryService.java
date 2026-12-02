package islamdin.ru.Service;

import islamdin.ru.Models.Category;
import islamdin.ru.Repository.CategoryRepository;
import islamdin.ru.Repository.ProductsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductsRepository products;

    @Transactional(readOnly = true)
    public List<Category> findAll() { return categories.findAll(); }

    @Transactional
    public Category create(Category category) {
        category.setId(null);
        category.setName(category.getName().trim());
        if (categories.existsByNameIgnoreCase(category.getName()))
            throw new IllegalArgumentException("Category already exists");
        return categories.save(category);
    }

    @Transactional
    public Category update(Long id, Category input) {
        Category existing = categories.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        String name = input.getName().trim();
        categories.findByNameIgnoreCase(name).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new IllegalArgumentException("Category already exists"); });
        existing.setName(name);
        existing.setDescription(input.getDescription());
        existing.setActive(input.isActive());
        return categories.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!categories.existsById(id)) throw new IllegalArgumentException("Category not found");
        if (products.existsByCategoryRefId(id)) throw new IllegalArgumentException("Category is assigned to products");
        categories.deleteById(id);
    }
}
