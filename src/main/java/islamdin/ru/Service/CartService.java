
package islamdin.ru.Service;

import islamdin.ru.Models.Cart;
import islamdin.ru.Models.CartItem;
import islamdin.ru.Models.Dto.CartItemResponse;
import islamdin.ru.Models.Dto.CartResponse;
import islamdin.ru.Models.Product;
import islamdin.ru.Models.User;
import islamdin.ru.Repository.CartItemRepository;
import islamdin.ru.Repository.CartRepository;
import islamdin.ru.Repository.UserRepository;
import islamdin.ru.Repository.ProductVariantRepository;
import islamdin.ru.Models.ProductVariant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductService productService;
    private final ProductVariantRepository variantRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductService productService,
            ProductVariantRepository variantRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productService = productService;
        this.variantRepository = variantRepository;
    }

    @Transactional
    public Cart getCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("Пользователь не найден"));

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    @Transactional
    public Cart addItem(Long userId, Long productId, int quantity) {
        return addItem(userId, productId, null, quantity);
    }

    @Transactional
    public Cart addItem(Long userId, Long productId, Long variantId, int quantity) {
        if (quantity <= 0) {
            throw new RuntimeException(
                    "Количество должно быть больше нуля"
            );
        }

        Cart cart = getCart(userId);
        Product product = productService.getProductById(productId);
        ProductVariant variant = variantId == null ? null : variantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(() -> new RuntimeException("Вариант товара не найден"));

        CartItem item = cartItemRepository
                .findByCartIdAndProductIdAndVariantId(cart.getId(), productId, variantId)
                .orElse(null);

        int newQuantity = quantity;

        if (item != null) {
            newQuantity += item.getQuantity();
        }

        int available = variant == null ? product.getQuantity() : variant.getStock();
        if (!product.getVariants().isEmpty() && variant == null)
            throw new RuntimeException("Для товара необходимо выбрать размер/вариант");
        if (newQuantity > available) {
            throw new RuntimeException(
                    "Недостаточно товара на складе"
            );
        }

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setVariant(variant);
        }

        item.setQuantity(newQuantity);
        cartItemRepository.save(item);

        return cart;
    }

    @Transactional
    public CartResponse getCartResponse(Long userId) {
        Cart cart = getCart(userId);

        List<CartItemResponse> items = cartItemRepository
                .findAllByCartId(cart.getId())
                .stream()
                .map(item -> {
                    Product product = item.getProduct();

                    BigDecimal price = item.getVariant() != null && item.getVariant().getPrice() != null
                            ? item.getVariant().getPrice() : product.getPrice();
                    BigDecimal subtotal = price
                            .multiply(
                                    BigDecimal.valueOf(item.getQuantity())
                            );

                    return new CartItemResponse(
                            product.getId(),
                            item.getVariant() == null ? null : item.getVariant().getId(),
                            item.getVariant() == null ? null : item.getVariant().getSize(),
                            item.getVariant() == null ? null : item.getVariant().getNumericSize(),
                            item.getVariant() == null ? null : item.getVariant().getColor(),
                            product.getName(),
                            price,
                            item.getQuantity(),
                            subtotal
                    );
                })
                .toList();

        BigDecimal totalPrice = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                items,
                totalPrice
        );
    }

    @Transactional
    public void removeItem(Long userId, Long productId) {
        removeItem(userId, productId, null);
    }

    @Transactional
    public void removeItem(Long userId, Long productId, Long variantId) {
        Cart cart = getCart(userId);

        CartItem item = cartItemRepository
                .findByCartIdAndProductIdAndVariantId(cart.getId(), productId, variantId)
                .orElseThrow(() -> new RuntimeException(
                        "Товар не найден в корзине"
                ));

        cartItemRepository.delete(item);
    }

    @Transactional
    public Cart updateItemQuantity(
            Long userId,
            Long productId,
            int quantity
    ) {
        return updateItemQuantity(userId, productId, null, quantity);
    }

    @Transactional
    public Cart updateItemQuantity(Long userId, Long productId, Long variantId, int quantity) {
        if (quantity <= 0) {
            throw new RuntimeException(
                    "Количество должно быть больше нуля"
            );
        }

        Cart cart = getCart(userId);

        CartItem item = cartItemRepository
                .findByCartIdAndProductIdAndVariantId(cart.getId(), productId, variantId)
                .orElseThrow(() -> new RuntimeException(
                        "Товар не найден в корзине"
                ));

        Product product = item.getProduct();

        int available = item.getVariant() == null ? product.getQuantity() : item.getVariant().getStock();
        if (quantity > available) {
            throw new RuntimeException(
                    "Недостаточно товара на складе"
            );
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return cart;
    }
}
