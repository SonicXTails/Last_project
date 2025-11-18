package com.example.last_project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MainController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    // Калькулятор

    @GetMapping("/calculator")
    public String calculatorForm() {
        return "calculator";
    }

    @PostMapping("/calculator")
    public String calculate(
            @RequestParam("a") double a,
            @RequestParam("b") double b,
            @RequestParam("op") String op,
            Model model) {

        double result;
        String text;
        switch (op) {
            case "plus":
                result = a + b;
                text = a + " + " + b + " = " + result;
                break;
            case "minus":
                result = a - b;
                text = a + " - " + b + " = " + result;
                break;
            case "mul":
                result = a * b;
                text = a + " * " + b + " = " + result;
                break;
            case "div":
                if (b == 0) {
                    text = "Деление на ноль запрещено";
                } else {
                    result = a / b;
                    text = a + " / " + b + " = " + result;
                }
                break;
            default:
                text = "Неизвестная операция";
        }
        model.addAttribute("resultText", text);
        return "calculator-result";
    }

    // Конвертер валют

    @GetMapping("/converter")
    public String converterForm() {
        return "converter";
    }

    @PostMapping("/converter")
    public String convert(
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam("amount") double amount,
            Model model) {

        // примитивные курсы для практики
        double rate = 1.0;
        if (from.equals("RUB") && to.equals("USD")) rate = 0.011;
        else if (from.equals("USD") && to.equals("RUB")) rate = 90;
        else if (from.equals("RUB") && to.equals("EUR")) rate = 0.01;
        else if (from.equals("EUR") && to.equals("RUB")) rate = 95;

        double result = amount * rate;

        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("amount", amount);
        model.addAttribute("result", result);

        return "converter-result";
    }
}