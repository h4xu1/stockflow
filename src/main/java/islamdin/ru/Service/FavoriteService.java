package islamdin.ru.Service;

import islamdin.ru.Models.Favorite;
import islamdin.ru.Models.Dto.FavoriteProductDto;
import islamdin.ru.Models.Product;
import islamdin.ru.Models.User;
import islamdin.ru.Repository.FavoriteRepository;
import islamdin.ru.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public List<FavoriteProductDto> getFavorites(Long userId) {
        requireUser(userId);
        return findFavoriteProducts(userId);
    }

    @Transactional
    public List<FavoriteProductDto> addFavorite(Long userId, Long productId) {
        User user = requireUser(userId);
        Product product = productService.getProductById(productId);

        if (!favoriteRepository.existsByUserIdAndProductId(userId, productId)) {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setProduct(product);
            favoriteRepository.save(favorite);
        }

        return findFavoriteProducts(userId);
    }

    @Transactional
    public List<FavoriteProductDto> removeFavorite(Long userId, Long productId) {
        requireUser(userId);
        favoriteRepository.deleteByUserIdAndProductId(userId, productId);
        return findFavoriteProducts(userId);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    private List<FavoriteProductDto> findFavoriteProducts(Long userId) {
        return favoriteRepository.findAllByUserId(userId)
                .stream()
                .map(Favorite::getProduct)
                .map(FavoriteProductDto::from)
                .toList();
    }
}
