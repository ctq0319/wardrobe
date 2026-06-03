package com.wardrobe.controller;

import com.wardrobe.entity.Cart;
import com.wardrobe.entity.User;
import com.wardrobe.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Cart> cartItems = cartService.findByUser(user.getId());
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartCount", cartItems.size());

        double total = cartItems.stream()
                .mapToDouble(c -> c.getClothing().getPrice().doubleValue() * c.getQuantity())
                .sum();
        model.addAttribute("total", total);
        return "user/cart";
    }

    @PostMapping("/cart/add/{clothingId}")
    public String addToCart(@PathVariable Long clothingId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            cartService.addToCart(user, clothingId, quantity);
            ra.addFlashAttribute("success", "已添加到购物车");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clothing/" + clothingId;
    }

    @PostMapping("/cart/update/{cartId}")
    public String updateCart(@PathVariable Long cartId,
                             @RequestParam int quantity,
                             HttpSession session,
                             RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            cartService.updateQuantity(user.getId(), cartId, quantity);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove/{cartId}")
    public String removeFromCart(@PathVariable Long cartId,
                                 HttpSession session,
                                 RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            cartService.removeFromCart(user.getId(), cartId);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }
}
