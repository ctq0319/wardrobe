package com.wardrobe.controller;

import com.wardrobe.entity.User;
import com.wardrobe.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) String phone,
                             RedirectAttributes ra) {
        if (!password.equals(confirmPassword)) {
            ra.addFlashAttribute("error", "两次密码不一致");
            return "redirect:/register";
        }
        try {
            userService.register(username, password, email, phone);
            ra.addFlashAttribute("success", "注册成功，请登录");
            return "redirect:/login";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        User user = userService.login(username, password);
        if (user != null) {
            if (user.getStatus() == 0) {
                ra.addFlashAttribute("error", "账号已被禁用");
                return "redirect:/login";
            }
            session.setAttribute("user", user);
            return "redirect:/";
        }
        ra.addFlashAttribute("error", "用户名或密码错误");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        User sessionUser = (User) session.getAttribute("user");
        User user = userService.findById(sessionUser.getId());
        model.addAttribute("user", user);
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String password,
                                HttpSession session,
                                RedirectAttributes ra) {
        User sessionUser = (User) session.getAttribute("user");
        try {
            userService.updateProfile(sessionUser.getId(), email, phone, password);
            User updated = userService.findById(sessionUser.getId());
            session.setAttribute("user", updated);
            ra.addFlashAttribute("success", "个人信息更新成功");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
