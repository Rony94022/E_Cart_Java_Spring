package com.gravity.ecart.controller;

import com.gravity.ecart.dto.CartSummary;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.service.CartService;
import com.gravity.ecart.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public String viewCart(Authentication authentication, Model model) {
        User user = requireUser(authentication);
        CartSummary summary = cartService.getCartSummary(user);
        model.addAttribute("cartSummary", summary);
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(Authentication authentication,
                            @RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(required = false) String redirectTo,
                            RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        try {
            cartService.addToCart(user, productId, quantity);
            redirectAttributes.addFlashAttribute("cartToast", "Added item to your ECart shopping cart.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        if (redirectTo != null && redirectTo.startsWith("/") && !redirectTo.startsWith("//")) {
            return "redirect:" + redirectTo;
        }
        return "redirect:/cart";
    }

    @PostMapping("/buy-now")
    public String buyNow(Authentication authentication,
                         @RequestParam Long productId,
                         @RequestParam(defaultValue = "1") int quantity,
                         RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        try {
            cartService.addToCart(user, productId, quantity);
            return "redirect:/checkout";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/products/" + productId;
        }
    }

    @PostMapping("/update")
    public String updateQuantity(Authentication authentication,
                                 @RequestParam Long itemId,
                                 @RequestParam int quantity,
                                 RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        try {
            cartService.updateQuantity(user, itemId, quantity);
            redirectAttributes.addFlashAttribute("cartToast", "Cart quantity updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeItem(Authentication authentication,
                             @RequestParam Long itemId,
                             RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        cartService.removeItem(user, itemId);
        redirectAttributes.addFlashAttribute("cartToast", "Item removed from your cart.");
        return "redirect:/cart";
    }

    private User requireUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }
}
