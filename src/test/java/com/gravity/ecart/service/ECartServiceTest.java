package com.gravity.ecart.service;

import com.gravity.ecart.dto.CartSummary;
import com.gravity.ecart.dto.CheckoutForm;
import com.gravity.ecart.entity.*;
import com.gravity.ecart.repository.CartItemRepository;
import com.gravity.ecart.repository.OrderRepository;
import com.gravity.ecart.repository.ProductRepository;
import com.gravity.ecart.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ECartServiceTest {

    @Test
    void cartSummaryAppliesFreeDeliveryOver499() {
        Product shirt = new Product();
        shirt.setPrice(new BigDecimal("1299.00"));
        shirt.setMrp(new BigDecimal("2199.00"));

        CartItem item = new CartItem();
        item.setProduct(shirt);
        item.setQuantity(2);

        CartSummary summary = new CartSummary(List.of(item));
        assertEquals(2, summary.getTotalQuantity());
        assertEquals(new BigDecimal("2598.00"), summary.getSubtotal());
        assertEquals(new BigDecimal("1800.00"), summary.getTotalSavings());
        assertEquals(BigDecimal.ZERO, summary.getDeliveryFee());
        assertTrue(summary.isFreeDeliveryEligible());
    }

    @Test
    void cartSummaryChargesDeliveryBelow499() {
        Product cable = new Product();
        cable.setPrice(new BigDecimal("299.00"));
        cable.setMrp(new BigDecimal("499.00"));

        CartItem item = new CartItem();
        item.setProduct(cable);
        item.setQuantity(1);

        CartSummary summary = new CartSummary(List.of(item));
        assertEquals(new BigDecimal("49.00"), summary.getDeliveryFee());
        assertEquals(new BigDecimal("348.00"), summary.getGrandTotal());
        assertEquals(new BigDecimal("200.00"), summary.getAmountForFreeDelivery());
    }

    @Test
    void productDiscountAndSpecParsingWork() {
        Product p = new Product();
        p.setPrice(new BigDecimal("1499.00"));
        p.setMrp(new BigDecimal("2499.00"));
        p.setSpecs("Fabric:Cotton;Fit:Slim Fit");
        p.setDescription("Point one|Point two");

        assertEquals(40, p.getDiscountPercent());
        assertEquals("Cotton", p.getSpecMap().get("Fabric"));
        assertEquals("Slim Fit", p.getSpecMap().get("Fit"));
        assertEquals(2, p.getHighlights().size());
    }

    @Test
    void placeOrderWithCardMasksNumberDecrementsStockAndClearsCart() {
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);
        ProductRepository productRepo = Mockito.mock(ProductRepository.class);
        UserRepository userRepo = Mockito.mock(UserRepository.class);
        CartService cartService = Mockito.mock(CartService.class);

        User user = new User();
        user.setId(1L);
        user.setFullName("Aarav Sharma");
        user.setEmail("demo@ecart.in");

        Product phone = new Product();
        phone.setId(10L);
        phone.setName("Nova X5 Pro 5G");
        phone.setBrand("NovaTech");
        phone.setImageUrl("/images/products/mobile-nova.jpg");
        phone.setPrice(new BigDecimal("24999.00"));
        phone.setMrp(new BigDecimal("31999.00"));
        phone.setStockQuantity(10);

        CartItem cartItem = new CartItem();
        cartItem.setProduct(phone);
        cartItem.setQuantity(2);

        when(cartService.getCartSummary(user)).thenReturn(new CartSummary(List.of(cartItem)));
        when(productRepo.findById(10L)).thenReturn(Optional.of(phone));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CheckoutForm form = new CheckoutForm();
        form.setShippingName("Aarav Sharma");
        form.setShippingPhone("9876543210");
        form.setShippingAddress("42 MG Road");
        form.setShippingCity("Bengaluru");
        form.setShippingState("Karnataka");
        form.setShippingPincode("560038");
        form.setPaymentMethod("CARD");
        form.setCardHolder("Aarav Sharma");
        form.setCardNumber("4111 1111 1111 4242");
        form.setCardExpiry("09/29");
        form.setCardCvv("123");

        OrderService orderService = new OrderService(orderRepo, productRepo, userRepo, cartService);
        Order order = orderService.placeOrder(user, form);

        assertEquals(8, phone.getStockQuantity());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertNotNull(order.getPayment());
        assertEquals(PaymentStatus.PAID, order.getPayment().getPaymentStatus());
        assertTrue(order.getPayment().getMaskedInstrument().endsWith("4242"));
        assertFalse(order.getPayment().getMaskedInstrument().contains("4111"));
        assertEquals(new BigDecimal("49998.00"), order.getTotalAmount());
        verify(cartService).clearCart(user);
    }
}
