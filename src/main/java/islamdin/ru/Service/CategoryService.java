package islamdin.ru.Service;

import islamdin.ru.Models.Category;
import islamdin.ru.Repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repository;

    public List<Category> findAll() {
        return repository.findAll();
    }

    public Category findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Категория не найдена"));
    }

    public Category findByName(String name) {
        return repository.findByNameIgnoreCase(name.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Категория не найдена"));
    }

    @Transactional
    public Category create(Category category) {
        String cleanName = category.getName().trim();

        if (repository.existsByNameIgnoreCase(cleanName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Категория с таким названием уже существует");
        }

        Category newCategory = new Category();
        newCategory.setName(cleanName);
        return repository.save(newCategory);
    }

    @Transactional
    public Category update(Long id, Category updatedData) {
        Category existing = findById(id);
        String cleanName = updatedData.getName().trim();

        // Проверяем, не занято ли новое имя другой категорией
        if (!existing.getName().equalsIgnoreCase(cleanName) && repository.existsByNameIgnoreCase(cleanName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Категория с таким названием уже существует");
        }

        existing.setName(cleanName);
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Category existing = findById(id);
        repository.delete(existing);
    }
}
