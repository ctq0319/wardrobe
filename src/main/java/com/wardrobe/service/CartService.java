package com.wardrobe.service;

import com.wardrobe.entity.Cart;
import com.wardrobe.entity.Clothing;
import com.wardrobe.entity.User;
import com.wardrobe.repository.CartRepository;
import com.wardrobe.repository.ClothingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ClothingRepository clothingRepository;

    public CartService(CartRepository cartRepository, ClothingRepository clothingRepository) {
        this.cartRepository = cartRepository;
        this.clothingRepository = clothingRepository;
    }

    public List<Cart> findByUser(Long userId) {
        return cartRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public int cartCount(Long userId) {
        return cartRepository.countByUserId(userId);
    }

    @Transactional
    public void addToCart(User user, Long clothingId, int quantity) {
        Clothing clothing = clothingRepository.findById(clothingId)
                .orElseThrow(() -> new RuntimeException("服装不存在"));
        if (clothing.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        Optional<Cart> existing = cartRepository.findByUserIdAndClothingId(user.getId(), clothingId);
        if (existing.isPresent()) {
            Cart cart = existing.get();
            cart.setQuantity(cart.getQuantity() + quantity);
            cartRepository.save(cart);
        } else {
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setClothing(clothing);
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
    }

    @Transactional
    public void updateQuantity(Long userId, Long cartId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("购物车不存在"));
        if (!cart.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (quantity <= 0) {
            cartRepository.delete(cart);
        } else {
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
    }

    @Transactional
    public void removeFromCart(Long userId, Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("购物车不存在"));
        if (!cart.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        cartRepository.delete(cart);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }
}
