package com.wardrobe.service;

import com.wardrobe.entity.*;
import com.wardrobe.repository.CartRepository;
import com.wardrobe.repository.ClothingRepository;
import com.wardrobe.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ClothingRepository clothingRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        ClothingRepository clothingRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.clothingRepository = clothingRepository;
    }

    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    @Transactional
    public Order createOrder(User user) {
        List<Cart> cartItems = cartRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(user);
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;
        for (Cart cart : cartItems) {
            Clothing clothing = cart.getClothing();
            if (clothing.getStock() < cart.getQuantity()) {
                throw new RuntimeException("【" + clothing.getName() + "】库存不足");
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setClothing(clothing);
            item.setQuantity(cart.getQuantity());
            item.setPrice(clothing.getPrice());
            order.getItems().add(item);

            total = total.add(clothing.getPrice().multiply(new BigDecimal(cart.getQuantity())));

            clothing.setStock(clothing.getStock() - cart.getQuantity());
            clothingRepository.save(clothing);
        }

        order.setTotalAmount(total);
        orderRepository.save(order);
        cartRepository.deleteByUserId(user.getId());
        return order;
    }

    @Transactional
    public void updateStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        order.setStatus(status);
        orderRepository.save(order);
    }

    public long countByStatus(String status) {
        return orderRepository.countByStatus(status);
    }

    public long countAll() {
        return orderRepository.count();
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return date + uuid;
    }
}
