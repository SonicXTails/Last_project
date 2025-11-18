package com.example.last_project.controller;

import com.example.last_project.model.Role;
import com.example.last_project.repository.RoleRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/roles")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("roles", roleRepository.findAll());
        return "roles-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("role", new Role());
        return "roles-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("role") Role role,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "roles-form";
        }
        roleRepository.save(role);
        return "redirect:/admin/roles";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Role> opt = roleRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/roles";
        }
        model.addAttribute("role", opt.get());
        return "roles-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("role") Role role,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "roles-form";
        }
        role.setId(id);
        roleRepository.save(role);
        return "redirect:/admin/roles";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        roleRepository.deleteById(id);
        return "redirect:/admin/roles";
    }
}