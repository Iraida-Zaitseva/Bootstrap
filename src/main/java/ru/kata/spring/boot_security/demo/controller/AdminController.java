package ru.kata.spring.boot_security.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kata.spring.boot_security.demo.model.UserEntity;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String getAdminPage(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("allRoles", roleService.getAllRoles());
        return "admin";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new UserEntity());
        model.addAttribute("allRoles", roleService.getAllRoles());
        return "createUser";
    }

    @PostMapping("/save")
    public String saveUser(@ModelAttribute("user") UserEntity user,
                           @RequestParam(value = "roleIds", required = false) Set<Long> roleIds,
                           Model model) {
        try {
            userService.createUser(user, roleIds);
            return "redirect:/admin";
        } catch (RuntimeException e) {
            model.addAttribute("user", user);
            model.addAttribute("allRoles", roleService.getAllRoles());
            model.addAttribute("errorMessage", e.getMessage());
            return "createUser";
        }
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute("user") UserEntity user,
                             @RequestParam(value = "roleIds", required = false) Set<Long> roleIds,
                             Model model) {
        try {
            userService.updateUser(user, roleIds);
            return "redirect:/admin";
        } catch (RuntimeException e) {

            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("allRoles", roleService.getAllRoles());
            model.addAttribute("errorMessage", e.getMessage());
            return "admin";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User with ID " + id + " deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error deleting user with ID " + id + ": " + e.getMessage());
        }
        return "redirect:/admin";
    }
}
