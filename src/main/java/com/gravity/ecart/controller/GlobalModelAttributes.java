package com.gravity.ecart.controller;

import com.gravity.ecart.entity.Category;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.service.CartService;
import com.gravity.ecart.service.ProductService;
import com.gravity.ecart.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

    private final ProductService productService;
    private final UserService userService;
    private final CartService cartService;

    public GlobalModelAttributes(ProductService productService,
                                 UserService userService,
                                 CartService cartService) {
        this.productService = productService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @ModelAttribute("navCategories")
    public List<Category> navCategories() {
        return productService.getAllCategories();
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    @ModelAttribute("cartCount")
    public int cartCount(Authentication authentication) {
        User user = currentUser(authentication);
        return cartService.getCartCount(user);
    }
}
