package com.wardrobe.controller;

import com.wardrobe.entity.Clothing;
import com.wardrobe.entity.User;
import com.wardrobe.service.ClothingService;
import com.wardrobe.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ClothingController {

    private final ClothingService clothingService;
    private final CartService cartService;

    public ClothingController(ClothingService clothingService, CartService cartService) {
        this.clothingService = clothingService;
        this.cartService = cartService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        Model model, HttpSession session) {
        List<Clothing> list;
        if (keyword != null && !keyword.isBlank()) {
            list = clothingService.search(keyword);
        } else if (category != null && !category.isBlank()) {
            list = clothingService.findByCategory(category);
        } else {
            list = clothingService.findAllActive();
        }
        model.addAttribute("clothingList", list);
        model.addAttribute("categories", clothingService.getCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentCategory", category);

        User user = (User) session.getAttribute("user");
        if (user != null) {
            model.addAttribute("cartCount", cartService.cartCount(user.getId()));
        }
        return "user/index";
    }

    @GetMapping("/clothing/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        Clothing clothing = clothingService.findById(id);
        if (clothing == null || clothing.getStatus() == 0) {
            return "redirect:/";
        }
        model.addAttribute("clothing", clothing);

        User user = (User) session.getAttribute("user");
        if (user != null) {
            model.addAttribute("cartCount", cartService.cartCount(user.getId()));
        }
        return "user/detail";
    }
}
