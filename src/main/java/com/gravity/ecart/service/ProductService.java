package com.gravity.ecart.service;

import com.gravity.ecart.dto.ProductForm;
import com.gravity.ecart.entity.Category;
import com.gravity.ecart.entity.Product;
import com.gravity.ecart.repository.CategoryRepository;
import com.gravity.ecart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc();
    }

    public Optional<Category> getCategoryBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findBySlugIgnoreCase(slug.trim());
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueOrderByIdAsc();
    }

    public List<Product> getTopDeals(int limit) {
        return productRepository.findAll().stream()
                .sorted(Comparator.comparingInt(Product::getDiscountPercent).reversed())
                .limit(limit)
                .toList();
    }

    public List<Product> getByCategorySlug(String slug) {
        return productRepository.findByCategorySlugIgnoreCase(slug);
    }

    public Optional<Product> getById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getRelatedProducts(Product product, int limit) {
        return productRepository.findByCategoryIdAndIdNotOrderByRatingDesc(
                product.getCategory().getId(), product.getId()
        ).stream().limit(limit).toList();
    }

    public List<Product> search(String categorySlug, String query, BigDecimal minPrice,
                                BigDecimal maxPrice, Double minRating, boolean inStockOnly, String sort) {
        String cleanCat = categorySlug == null ? "" : categorySlug.trim();
        String cleanQuery = query == null ? "" : query.trim();

        List<Product> results = productRepository.searchProducts(
                cleanCat, cleanQuery, minPrice, maxPrice, minRating, inStockOnly
        );

        String sortKey = sort == null ? "featured" : sort.trim().toLowerCase();
        return switch (sortKey) {
            case "price_asc" -> results.stream().sorted(Comparator.comparing(Product::getPrice)).toList();
            case "price_desc" -> results.stream().sorted(Comparator.comparing(Product::getPrice).reversed()).toList();
            case "rating" -> results.stream().sorted(Comparator.comparing(Product::getRating).reversed()).toList();
            case "discount" -> results.stream().sorted(Comparator.comparingInt(Product::getDiscountPercent).reversed()).toList();
            default -> results.stream()
                    .sorted(Comparator.comparing(Product::getFeatured).reversed()
                            .thenComparing(Product::getRating, Comparator.reverseOrder()))
                    .toList();
        };
    }

    @Transactional
    public Product saveFromForm(ProductForm form) {
        if (form.getName() == null || form.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (form.getPrice() == null || form.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid category."));

        Product product = form.getId() != null
                ? productRepository.findById(form.getId()).orElse(new Product())
                : new Product();

        String sku = (form.getSku() == null || form.getSku().isBlank())
                ? (product.getSku() != null ? product.getSku() : "EC-" + System.currentTimeMillis() % 1000000)
                : form.getSku().trim().toUpperCase();
        boolean skuChanged = product.getId() == null || !sku.equalsIgnoreCase(product.getSku());
        if (skuChanged && productRepository.existsBySkuIgnoreCase(sku)) {
            throw new IllegalArgumentException("A product with SKU '" + sku + "' already exists.");
        }
        product.setSku(sku);
        product.setName(form.getName().trim());
        product.setBrand(form.getBrand() == null || form.getBrand().isBlank() ? "ECart" : form.getBrand().trim());
        product.setCategory(category);
        product.setPrice(form.getPrice());
        product.setMrp(form.getMrp() != null && form.getMrp().compareTo(form.getPrice()) >= 0
                ? form.getMrp() : form.getPrice());
        product.setStockQuantity(form.getStockQuantity() == null || form.getStockQuantity() < 0 ? 0 : form.getStockQuantity());
        product.setRating(form.getRating() == null ? (product.getRating() != null ? product.getRating() : 4.3)
                : Math.min(5.0, Math.max(1.0, form.getRating())));
        product.setReviewCount(form.getReviewCount() == null ? (product.getReviewCount() != null ? product.getReviewCount() : 0)
                : Math.max(0, form.getReviewCount()));
        product.setImageUrl(form.getImageUrl() == null || form.getImageUrl().isBlank()
                ? category.getImageUrl() : form.getImageUrl().trim());
        product.setShortDescription(form.getShortDescription());
        if (form.getDescription() != null || product.getId() == null) {
            product.setDescription(form.getDescription());
        }
        product.setSpecs(form.getSpecs());
        product.setBadge(form.getBadge());
        product.setFeatured(form.isFeatured());
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
