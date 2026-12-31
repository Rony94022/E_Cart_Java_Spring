package com.gravity.ecart.controller;

import com.gravity.ecart.dto.CartSummary;
import com.gravity.ecart.dto.CheckoutForm;
import com.gravity.ecart.entity.Order;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.service.CartService;
import com.gravity.ecart.service.OrderService;
import com.gravity.ecart.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    public OrderController(OrderService orderService, CartService cartService, UserService userService) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        CartSummary summary = cartService.getCartSummary(user);
        if (summary.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty. Add products to checkout.");
            return "redirect:/cart";
        }
        CheckoutForm form = new CheckoutForm();
        form.setShippingName(user.getFullName());
        form.setShippingPhone(user.getPhone());
        form.setShippingAddress(user.getAddress());
        form.setShippingCity(user.getCity());
        form.setShippingState(user.getState());
        form.setShippingPincode(user.getPincode());
        form.setCardHolder(user.getFullName());

        model.addAttribute("cartSummary", summary);
        model.addAttribute("checkoutForm", form);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(Authentication authentication,
                             @ModelAttribute CheckoutForm checkoutForm,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        try {
            Order order = orderService.placeOrder(user, checkoutForm);
            redirectAttributes.addFlashAttribute("orderPlaced", true);
            return "redirect:/orders/" + order.getOrderNumber();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cartSummary", cartService.getCartSummary(user));
            model.addAttribute("checkoutForm", checkoutForm);
            return "checkout";
        }
    }

    @GetMapping("/orders")
    public String myOrders(Authentication authentication, Model model) {
        User user = requireUser(authentication);
        model.addAttribute("orders", orderService.getOrdersForUser(user));
        return "orders";
    }

    @GetMapping("/orders/{orderNumber}")
    public String orderDetail(Authentication authentication,
                              @PathVariable String orderNumber,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        Order order = orderService.getUserOrderByNumber(user, orderNumber).orElse(null);
        if (order == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Order not found.");
            return "redirect:/orders";
        }
        String estimatedDelivery = order.getCreatedAt().toLocalDate().plusDays(3)
                .format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy"));
        model.addAttribute("order", order);
        model.addAttribute("estimatedDelivery", estimatedDelivery);
        model.addAttribute("todayDate", LocalDate.now());
        return "order-detail";
    }

    @PostMapping("/orders/{orderNumber}/cancel")
    public String cancelOrder(Authentication authentication,
                              @PathVariable String orderNumber,
                              RedirectAttributes redirectAttributes) {
        User user = requireUser(authentication);
        try {
            orderService.cancelOrder(user, orderNumber);
            redirectAttributes.addFlashAttribute("successMessage", "Order " + orderNumber + " has been cancelled.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + orderNumber;
    }

    private User requireUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }
}
