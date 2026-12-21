package com.example.store.repository;

import com.example.store.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
    Optional<Product> findByIdAndActiveTrue(Long id);

    @Query("select p from Product p where p.active = true " +
           "and (:category is null or lower(p.category) = lower(:category)) " +
           "and (:q is null or lower(p.name) like lower(concat('%', :q, '%')))")
    Page<Product> searchActive(@Param("category") String category, @Param("q") String q, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
