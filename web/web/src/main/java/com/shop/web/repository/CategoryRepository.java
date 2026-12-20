package com.shop.web.repository;


import com.shop.web.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Integer>
{
 Optional<Category> findByName(String name);
 @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(concat('%', :query, '%'))")
 List<Category> searchCategories(@Param("query") String query);
}
