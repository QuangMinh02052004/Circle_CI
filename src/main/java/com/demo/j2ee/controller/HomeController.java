package com.demo.j2ee.controller;

import com.demo.j2ee.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Web MVC controller serving server-side rendered pages via Thymeleaf.
 *
 * <p>Demonstrates the traditional J2EE Servlet + JSP/template pattern
 * using Spring MVC and Thymeleaf instead of raw JSP.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;

    /**
     * Renders the home/dashboard page listing all products.
     *
     * @param model Spring MVC model passed to the Thymeleaf template
     * @return the logical view name (resolves to templates/index.html)
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("totalProducts", productService.findAll().size());
        model.addAttribute("inStockCount", productService.findInStock().size());
        return "index";
    }
}
