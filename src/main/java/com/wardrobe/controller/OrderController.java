package com.wardrobe.controller;

import com.wardrobe.entity.Order;
import com.wardrobe.entity.User;
import com.wardrobe.service.OrderService;
import com.wardrobe.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping("/orders")
    public String orders(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Order> orders = orderService.findByUser(user.getId());
        model.addAttribute("orders", orders);
        model.addAttribute("cartCount", cartService.cartCount(user.getId()));
        return "user/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Order order = orderService.findById(id);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        model.addAttribute("cartCount", cartService.cartCount(user.getId()));
        return "user/order_detail";
    }

    @PostMapping("/orders/create")
    public String createOrder(HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            orderService.createOrder(user);
            ra.addFlashAttribute("success", "下单成功");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/orders/cancel/{id}")
    public String cancelOrder(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        Order order = orderService.findById(id);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }
        if (!"PENDING".equals(order.getStatus())) {
            ra.addFlashAttribute("error", "只能取消待处理订单");
            return "redirect:/orders";
        }
        orderService.updateStatus(id, "CANCELLED");
        ra.addFlashAttribute("success", "订单已取消");
        return "redirect:/orders";
    }
}
