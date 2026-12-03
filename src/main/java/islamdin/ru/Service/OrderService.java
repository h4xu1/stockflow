package islamdin.ru.Service;

import islamdin.ru.Models.*;
import islamdin.ru.Models.Dto.CheckoutRequest;
import islamdin.ru.Models.Dto.OrderItemResponseDto;
import islamdin.ru.Models.Dto.OrderResponseDto;
import islamdin.ru.Repository.CartRepository;
import islamdin.ru.Repository.OrderRepository;
import islamdin.ru.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponseDto checkout(Long userId, CheckoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Корзина не найдена"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Корзина пуста");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.NEW);
        order.setContactEmail(request.email() == null ? null : request.email().trim());
        order.setDeliveryAddress(request.deliveryAddress().trim());


        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            if (quantity <= 0 || product.getQuantity() < quantity) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Недостаточно товара на складе: " + product.getName());
            }

            // Создаём позицию заказа
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPriceAtOrder(product.getPrice());

            orderItems.add(orderItem);

            // Считаем сумму и списываем остаток со склада
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalPrice = totalPrice.add(subtotal);
            product.setQuantity(product.getQuantity() - quantity);
        }

        order.setItems(orderItems);
        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);

        // Очищаем корзину после оформления
        cart.getItems().clear();

        return toDto(savedOrder);
    }

    // Получить все заказы (для админа)
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getAll() {
        return orderRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    // Получить заказ по ID (для админа)
    @Transactional(readOnly = true)
    public OrderResponseDto findById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
        return toDto(order);
    }

    // Получить конкретный заказ пользователя с проверкой владельца (для контроллера юзера)
    @Transactional(readOnly = true)
    public OrderResponseDto findByIdForUser(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        if (!order.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к чужому заказу");
        }
        return toDto(order);
    }

    // Получить все заказы пользователя
    @Transactional(readOnly = true)
    public List<OrderResponseDto> findAllByUserId(Long userId) {
        return orderRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }

    // Фильтр по статусу (для админа)
    @Transactional(readOnly = true)
    public List<OrderResponseDto> findAllByStatus(OrderStatus status) {
        return orderRepository.findAllByStatus(status).stream()
                .map(this::toDto)
                .toList();
    }

    // Обновить статус заказа (для админа)
    @Transactional
    public OrderResponseDto updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
        order.setStatus(newStatus);
        return toDto(orderRepository.save(order));
    }

    private OrderResponseDto toDto(Order order) {
        List<OrderItemResponseDto> items = order.getItems() == null
                ? List.of()
                : order.getItems().stream()
                .map(this::toItemDto)
                .toList();

        return new OrderResponseDto(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getUsername(),
                order.getContactEmail(),
                order.getDeliveryAddress(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getTotalPrice(),
                items
        );
    }

    private OrderItemResponseDto toItemDto(OrderItem item) {
        return new OrderItemResponseDto(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPriceAtOrder()
        );
    }
}
