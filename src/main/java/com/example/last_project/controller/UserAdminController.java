package com.example.last_project.controller;

import com.example.last_project.model.Role;
import com.example.last_project.model.User;
import com.example.last_project.repository.RoleRepository;
import com.example.last_project.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserAdminController(UserRepository userRepository,
                               RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "users-list";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<User> opt = userRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/users";
        }
        model.addAttribute("user", opt.get());
        model.addAttribute("allRoles", roleRepository.findAll());
        return "users-edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(value = "fullName", required = false) String fullName,
                         @RequestParam(value = "email", required = false) String email,
                         @RequestParam(value = "active", defaultValue = "false") boolean active,
                         @RequestParam(value = "roleIds", required = false) List<Long> roleIds) {

        Optional<User> opt = userRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/users";
        }

        User user = opt.get();
        if (fullName != null) user.setFullName(fullName);
        if (email != null) user.setEmail(email);
        user.setActive(active);

        Set<Role> newRoles = new HashSet<Role>();
        if (roleIds != null) {
            List<Role> roles = roleRepository.findAllById(roleIds);
            newRoles.addAll(roles);
        }
        user.setRoles(newRoles);

        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }
}