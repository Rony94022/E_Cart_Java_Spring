package com.gravity.ecart.controller;

import com.gravity.ecart.entity.Category;
import com.gravity.ecart.entity.Product;
import com.gravity.ecart.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class HomeController {

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Product> allProducts = productService.getAllProducts();
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        model.addAttribute("deals", productService.getTopDeals(6));
        model.addAttribute("shirts", productService.getByCategorySlug("shirts"));
        model.addAttribute("pants", productService.getByCategorySlug("pants"));
        model.addAttribute("mobiles", productService.getByCategorySlug("mobiles"));
        model.addAttribute("accessories", productService.getByCategorySlug("mobile-accessories"));
        model.addAttribute("laptops", productService.getByCategorySlug("laptops"));
        model.addAttribute("allProducts", allProducts);
        return "index";
    }

    @GetMapping("/products")
    public String products(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "false") boolean inStock,
            @RequestParam(defaultValue = "featured") String sort,
            Model model) {

        List<Product> results = productService.search(category, q, minPrice, maxPrice, minRating, inStock, sort);
        Category activeCategory = productService.getCategoryBySlug(category).orElse(null);

        model.addAttribute("products", results);
        model.addAttribute("activeCategory", activeCategory);
        model.addAttribute("categorySlug", category == null ? "" : category);
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("minRating", minRating);
        model.addAttribute("inStock", inStock);
        model.addAttribute("sort", sort);
        return "products";
    }

    @GetMapping("/deals")
    public String deals(Model model) {
        model.addAttribute("products", productService.getTopDeals(15));
        model.addAttribute("activeCategory", null);
        model.addAttribute("categorySlug", "");
        model.addAttribute("query", "");
        model.addAttribute("inStock", false);
        model.addAttribute("sort", "discount");
        model.addAttribute("dealsMode", true);
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getById(id).orElse(null);
        if (product == null) {
            return "redirect:/products";
        }
        String deliveryDate = LocalDate.now().plusDays(2)
                .format(DateTimeFormatter.ofPattern("EEEE, d MMM"));

        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", productService.getRelatedProducts(product, 4));
        model.addAttribute("deliveryDate", deliveryDate);
        return "product-detail";
    }
}
