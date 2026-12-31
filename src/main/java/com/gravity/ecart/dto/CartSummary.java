package com.gravity.ecart.dto;

import com.gravity.ecart.entity.CartItem;
import java.math.BigDecimal;
import java.util.List;

public class CartSummary {
    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("499.00");
    public static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("49.00");

    private final List<CartItem> items;
    private final int totalQuantity;
    private final BigDecimal subtotal;
    private final BigDecimal mrpTotal;
    private final BigDecimal totalSavings;
    private final BigDecimal deliveryFee;
    private final BigDecimal grandTotal;
    private final BigDecimal amountForFreeDelivery;

    public CartSummary(List<CartItem> items) {
        this.items = items;
        this.totalQuantity = items.stream().mapToInt(CartItem::getQuantity).sum();
        this.subtotal = items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.mrpTotal = items.stream()
                .map(CartItem::getLineMrpTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal savings = this.mrpTotal.subtract(this.subtotal);
        this.totalSavings = savings.compareTo(BigDecimal.ZERO) > 0 ? savings : BigDecimal.ZERO;

        if (items.isEmpty() || this.subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0) {
            this.deliveryFee = BigDecimal.ZERO;
            this.amountForFreeDelivery = BigDecimal.ZERO;
        } else {
            this.deliveryFee = STANDARD_DELIVERY_FEE;
            this.amountForFreeDelivery = FREE_DELIVERY_THRESHOLD.subtract(this.subtotal);
        }
        this.grandTotal = this.subtotal.add(this.deliveryFee);
    }

    public List<CartItem> getItems() { return items; }
    public int getTotalQuantity() { return totalQuantity; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getMrpTotal() { return mrpTotal; }
    public BigDecimal getTotalSavings() { return totalSavings; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public BigDecimal getAmountForFreeDelivery() { return amountForFreeDelivery; }
    public boolean isFreeDeliveryEligible() { return !items.isEmpty() && deliveryFee.compareTo(BigDecimal.ZERO) == 0; }
}
