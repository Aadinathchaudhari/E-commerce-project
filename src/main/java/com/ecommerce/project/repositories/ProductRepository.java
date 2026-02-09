package com.ecommerce.project.repositories;

import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

   // List<Product> findByCategory(Category category);

    //List<Product> findByProductName(String productName);

    Page<Product> findByProductNameLikeIgnoreCase(String keyword, Pageable pageDatails);

    Page<Product> findByCategoryOrderByPriceAsc(Category category, Pageable pageDatails);

    //Product findByProductName(String keyword);
}