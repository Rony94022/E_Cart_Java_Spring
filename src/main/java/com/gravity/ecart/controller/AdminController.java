package com.gravity.ecart.controller;

import com.gravity.ecart.dto.ProductForm;
import com.gravity.ecart.entity.OrderStatus;
import com.gravity.ecart.entity.Product;
import com.gravity.ecart.service.OrderService;
import com.gravity.ecart.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;

    public AdminController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping("/products")
    public String manageProducts(@RequestParam(required = false) Long editId, Model model) {
        ProductForm form = new ProductForm();
        if (editId != null) {
            Product existing = productService.getById(editId).orElse(null);
            if (existing != null) {
                form.setId(existing.getId());
                form.setSku(existing.getSku());
                form.setName(existing.getName());
                form.setBrand(existing.getBrand());
                form.setCategoryId(existing.getCategory().getId());
                form.setPrice(existing.getPrice());
                form.setMrp(existing.getMrp());
                form.setStockQuantity(existing.getStockQuantity());
                form.setRating(existing.getRating());
                form.setReviewCount(existing.getReviewCount());
                form.setImageUrl(existing.getImageUrl());
                form.setShortDescription(existing.getShortDescription());
                form.setDescription(existing.getDescription());
                form.setSpecs(existing.getSpecs());
                form.setBadge(existing.getBadge());
                form.setFeatured(Boolean.TRUE.equals(existing.getFeatured()));
            }
        }
        model.addAttribute("productForm", form);
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("orderStatuses", OrderStatus.values());
        return "admin";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute ProductForm productForm, RedirectAttributes redirectAttributes) {
        try {
            Product saved = productService.saveFromForm(productForm);
            redirectAttributes.addFlashAttribute("successMessage", "Saved product: " + saved.getName());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Product removed from catalog.");
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Cannot delete this product because it is referenced by existing carts or orders.");
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam OrderStatus status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Order status updated to " + status);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products#orders";
    }
}
