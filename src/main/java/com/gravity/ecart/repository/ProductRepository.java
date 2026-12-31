package com.gravity.ecart.repository;

import com.gravity.ecart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategorySlugIgnoreCase(String slug);

    List<Product> findByFeaturedTrueOrderByIdAsc();

    List<Product> findByCategoryIdAndIdNotOrderByRatingDesc(Long categoryId, Long excludeId);

    boolean existsBySkuIgnoreCase(String sku);

    @Query("""
        SELECT p FROM Product p
        WHERE (:categorySlug IS NULL OR :categorySlug = '' OR LOWER(p.category.slug) = LOWER(:categorySlug))
          AND (:query IS NULL OR :query = ''
               OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.shortDescription) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :query, '%')))
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:minRating IS NULL OR p.rating >= :minRating)
          AND (:inStockOnly = false OR p.stockQuantity > 0)
        """)
    List<Product> searchProducts(
            @Param("categorySlug") String categorySlug,
            @Param("query") String query,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") Double minRating,
            @Param("inStockOnly") boolean inStockOnly
    );
}
