package com.gravity.ecart.service;

import com.gravity.ecart.dto.CartSummary;
import com.gravity.ecart.entity.CartItem;
import com.gravity.ecart.entity.Product;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.repository.CartItemRepository;
import com.gravity.ecart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public CartSummary getCartSummary(User user) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByAddedAtDesc(user.getId());
        return new CartSummary(items);
    }

    public int getCartCount(User user) {
        if (user == null) {
            return 0;
        }
        return cartItemRepository.findByUserIdOrderByAddedAtDesc(user.getId()).stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    @Transactional
    public CartItem addToCart(User user, Long productId, int quantity) {
        if (quantity < 1) {
            quantity = 1;
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));

        if (product.getStockQuantity() <= 0) {
            throw new IllegalArgumentException(product.getName() + " is currently out of stock.");
        }

        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setUser(user);
                    ci.setProduct(product);
                    ci.setQuantity(0);
                    return ci;
                });

        int newQty = Math.min(item.getQuantity() + quantity, Math.min(product.getStockQuantity(), 10));
        item.setQuantity(newQty);
        return cartItemRepository.save(item);
    }

    @Transactional
    public void updateQuantity(User user, Long itemId, int quantity) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized cart update.");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }
        int maxAllowed = Math.min(Math.max(item.getProduct().getStockQuantity(), 1), 10);
        item.setQuantity(Math.min(quantity, maxAllowed));
        cartItemRepository.save(item);
    }

    @Transactional
    public void removeItem(User user, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId).orElse(null);
        if (item != null && item.getUser().getId().equals(user.getId())) {
            cartItemRepository.delete(item);
        }
    }

    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUserId(user.getId());
    }
}
