package com.gravity.ecart.service;

import com.gravity.ecart.dto.CartSummary;
import com.gravity.ecart.dto.CheckoutForm;
import com.gravity.ecart.entity.*;
import com.gravity.ecart.repository.OrderRepository;
import com.gravity.ecart.repository.ProductRepository;
import com.gravity.ecart.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
    }

    @Transactional
    public Order placeOrder(User user, CheckoutForm form) {
        CartSummary summary = cartService.getCartSummary(user);
        if (summary.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty. Add products before checking out.");
        }

        validateShipping(form);
        PaymentMethod method = parsePaymentMethod(form.getPaymentMethod());
        String maskedInstrument = validateAndMaskPayment(method, form);

        // Verify and reserve stock for every cart item
        for (CartItem cartItem : summary.getItems()) {
            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product no longer exists."));
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalArgumentException("Only " + product.getStockQuantity()
                        + " units left for " + product.getName() + ".");
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        if (form.isSaveAddressToProfile()) {
            user.setPhone(form.getShippingPhone().trim());
            user.setAddress(form.getShippingAddress().trim());
            user.setCity(form.getShippingCity().trim());
            user.setState(form.getShippingState().trim());
            user.setPincode(form.getShippingPincode().trim());
            userRepository.save(user);
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setSubtotal(summary.getSubtotal());
        order.setDiscountAmount(summary.getTotalSavings());
        order.setDeliveryFee(summary.getDeliveryFee());
        order.setTotalAmount(summary.getGrandTotal());
        order.setStatus(OrderStatus.CONFIRMED);
        order.setShippingName(form.getShippingName().trim());
        order.setShippingPhone(form.getShippingPhone().trim());
        order.setShippingAddress(form.getShippingAddress().trim());
        order.setShippingCity(form.getShippingCity().trim());
        order.setShippingState(form.getShippingState().trim());
        order.setShippingPincode(form.getShippingPincode().trim());

        for (CartItem cartItem : summary.getItems()) {
            Product p = cartItem.getProduct();
            OrderItem item = new OrderItem();
            item.setProduct(p);
            item.setProductName(p.getName());
            item.setProductBrand(p.getBrand());
            item.setProductImage(p.getImageUrl());
            item.setUnitPrice(p.getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setLineTotal(cartItem.getLineTotal());
            order.addItem(item);
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setUser(user);
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(method == PaymentMethod.COD ? PaymentStatus.PENDING : PaymentStatus.PAID);
        payment.setTransactionRef(generateTransactionRef(method));
        payment.setMaskedInstrument(maskedInstrument);
        payment.setAmount(summary.getGrandTotal());
        order.setPayment(payment);

        Order saved = orderRepository.save(order);
        cartService.clearCart(user);
        return saved;
    }

    public List<Order> getOrdersForUser(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Order> getUserOrderByNumber(User user, String orderNumber) {
        if ("ROLE_ADMIN".equals(user.getRole())) {
            return orderRepository.findByOrderNumber(orderNumber);
        }
        return orderRepository.findByOrderNumberAndUserId(orderNumber, user.getId());
    }

    @Transactional
    public Order cancelOrder(User user, String orderNumber) {
        Order order = getUserOrderByNumber(user, orderNumber)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Shipped or delivered orders cannot be cancelled.");
        }
        order.setStatus(OrderStatus.CANCELLED);
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() != null) {
                Product p = item.getProduct();
                p.setStockQuantity(p.getStockQuantity() + item.getQuantity());
                productRepository.save(p);
            }
        }
        if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.PAID) {
            order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
        }
        return orderRepository.save(order);
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        OrderStatus previous = order.getStatus();
        if (previous == status) {
            return;
        }
        if (previous == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled orders cannot be reopened.");
        }
        order.setStatus(status);
        if (status == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() != null) {
                    Product p = item.getProduct();
                    p.setStockQuantity(p.getStockQuantity() + item.getQuantity());
                    productRepository.save(p);
                }
            }
            if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.PAID) {
                order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
            }
        } else if (status == OrderStatus.DELIVERED && order.getPayment() != null
                && order.getPayment().getPaymentMethod() == PaymentMethod.COD) {
            order.getPayment().setPaymentStatus(PaymentStatus.PAID);
        }
        orderRepository.save(order);
    }

    private void validateShipping(CheckoutForm form) {
        if (isBlank(form.getShippingName()) || isBlank(form.getShippingPhone())
                || isBlank(form.getShippingAddress()) || isBlank(form.getShippingCity())
                || isBlank(form.getShippingState()) || isBlank(form.getShippingPincode())) {
            throw new IllegalArgumentException("Please complete all delivery address fields.");
        }
    }

    private PaymentMethod parsePaymentMethod(String raw) {
        try {
            return PaymentMethod.valueOf(raw == null ? "CARD" : raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return PaymentMethod.CARD;
        }
    }

    private String validateAndMaskPayment(PaymentMethod method, CheckoutForm form) {
        return switch (method) {
            case CARD -> {
                String digits = form.getCardNumber() == null ? "" : form.getCardNumber().replaceAll("\\D", "");
                if (digits.length() < 12) {
                    throw new IllegalArgumentException("Please enter a valid card number (at least 12 digits).");
                }
                if (isBlank(form.getCardExpiry()) || isBlank(form.getCardCvv())) {
                    throw new IllegalArgumentException("Please enter card expiry date and CVV.");
                }
                String last4 = digits.substring(digits.length() - 4);
                String holder = isBlank(form.getCardHolder()) ? "Cardholder" : form.getCardHolder().trim();
                yield holder + " •••• " + last4;
            }
            case UPI -> {
                String upi = form.getUpiId() == null ? "" : form.getUpiId().trim();
                if (!upi.contains("@") || upi.length() < 5) {
                    throw new IllegalArgumentException("Please enter a valid UPI ID (e.g. name@okaxis).");
                }
                yield "UPI: " + upi;
            }
            case NET_BANKING -> {
                String bank = isBlank(form.getBankName()) ? "State Bank of India" : form.getBankName().trim();
                yield "Net Banking • " + bank;
            }
            case COD -> "Cash on Delivery";
        };
    }

    private String generateOrderNumber() {
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "EC-" + Year.now().getValue() + "-" + code;
    }

    private String generateTransactionRef(PaymentMethod method) {
        String prefix = method == PaymentMethod.COD ? "COD" : "TXN";
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return prefix + "-" + token;
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
