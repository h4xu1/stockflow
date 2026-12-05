package islamdin.ru.Controller;

import islamdin.ru.Models.Category;
import islamdin.ru.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping
    public List<Category> all() {
        return service.findAll();
    }

    @GetMapping("/{name}")
    public Category byName(@PathVariable String name) {
        return service.findByName(name);
    }
}
