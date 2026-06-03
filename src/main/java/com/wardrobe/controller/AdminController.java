package com.wardrobe.controller;

import com.wardrobe.entity.Admin;
import com.wardrobe.entity.Clothing;
import com.wardrobe.entity.Order;
import com.wardrobe.entity.User;
import com.wardrobe.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final ClothingService clothingService;
    private final OrderService orderService;
    private final UserService userService;

    public AdminController(AdminService adminService, ClothingService clothingService,
                           OrderService orderService, UserService userService) {
        this.adminService = adminService;
        this.clothingService = clothingService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        Admin admin = adminService.login(username, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return "redirect:/admin/dashboard";
        }
        ra.addFlashAttribute("error", "用户名或密码错误");
        return "redirect:/admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("clothingCount", clothingService.findAll().size());
        model.addAttribute("orderCount", orderService.countAll());
        model.addAttribute("pendingCount", orderService.countByStatus("PENDING"));
        return "admin/dashboard";
    }

    // ========== Clothing Management ==========

    @GetMapping("/clothing")
    public String clothingList(Model model) {
        model.addAttribute("clothingList", clothingService.findAll());
        model.addAttribute("categories", clothingService.getCategories());
        return "admin/clothing";
    }

    @PostMapping("/clothing/add")
    public String addClothing(@RequestParam String name,
                              @RequestParam String description,
                              @RequestParam BigDecimal price,
                              @RequestParam String category,
                              @RequestParam String size,
                              @RequestParam String color,
                              @RequestParam Integer stock,
                              @RequestParam(required = false) MultipartFile image,
                              RedirectAttributes ra) {
        try {
            Clothing clothing = new Clothing();
            clothing.setName(name);
            clothing.setDescription(description);
            clothing.setPrice(price);
            clothing.setCategory(category);
            clothing.setSize(size);
            clothing.setColor(color);
            clothing.setStock(stock);
            clothingService.save(clothing, image);
            ra.addFlashAttribute("success", "添加成功");
        } catch (IOException e) {
            ra.addFlashAttribute("error", "图片上传失败: " + e.getMessage());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/clothing";
    }

    @PostMapping("/clothing/update/{id}")
    public String updateClothing(@PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam String description,
                                 @RequestParam BigDecimal price,
                                 @RequestParam String category,
                                 @RequestParam String size,
                                 @RequestParam String color,
                                 @RequestParam Integer stock,
                                 @RequestParam(required = false) MultipartFile image,
                                 RedirectAttributes ra) {
        try {
            Clothing clothing = new Clothing();
            clothing.setName(name);
            clothing.setDescription(description);
            clothing.setPrice(price);
            clothing.setCategory(category);
            clothing.setSize(size);
            clothing.setColor(color);
            clothing.setStock(stock);
            clothingService.update(id, clothing, image);
            ra.addFlashAttribute("success", "更新成功");
        } catch (IOException e) {
            ra.addFlashAttribute("error", "图片上传失败: " + e.getMessage());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/clothing";
    }

    @GetMapping("/clothing/delete/{id}")
    public String deleteClothing(@PathVariable Long id, RedirectAttributes ra) {
        try {
            clothingService.delete(id);
            ra.addFlashAttribute("success", "下架成功");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/clothing";
    }

    // ========== Order Management ==========

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "admin/orders";
    }

    @PostMapping("/orders/status/{id}")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    RedirectAttributes ra) {
        try {
            orderService.updateStatus(id, status);
            ra.addFlashAttribute("success", "订单状态更新成功");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // ========== User Management ==========

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/users/toggle/{id}")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.findById(id);
        if (user != null) {
            user.setStatus(user.getStatus() == 1 ? 0 : 1);
            userService.updateStatus(user);
            ra.addFlashAttribute("success", "用户状态已更新");
        }
        return "redirect:/admin/users";
    }
}
