package com.example.last_project.controller;

import com.example.last_project.dto.RegisterDto;
import com.example.last_project.model.User;
import com.example.last_project.repository.UserRepository;
import com.example.last_project.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Controller
public class
AuthController {

    private final UserService userService;
    private final UserRepository userRepository;

    public AuthController(UserService userService,
                          UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerDto") RegisterDto dto,
                             BindingResult bindingResult,
                             Model model) {

        // Проверка на уникальность логина и email
        if (userRepository.existsByUsername(dto.getUsername())) {
            bindingResult.rejectValue(
                    "username",
                    "username.exists",
                    "Пользователь с таким логином уже существует"
            );
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            bindingResult.rejectValue(
                    "email",
                    "email.exists",
                    "Пользователь с таким email уже существует"
            );
        }

        // Если есть ошибки валидации — возвращаем форму
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // Маппим DTO -> сущность User
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());

        try {
            userService.registerReader(user);
        } catch (DataIntegrityViolationException ex) {
            // На всякий случай ловим ошибки БД и показываем общее сообщение
            bindingResult.reject(
                    "dbError",
                    "Не удалось сохранить пользователя. Возможно, логин или email уже используются."
            );
            return "register";
        }

        // Успех — отправляем на страницу логина
        return "redirect:/login";
    }
}