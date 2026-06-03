package com.wardrobe.repository;

import com.wardrobe.entity.Clothing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ClothingRepository extends JpaRepository<Clothing, Long> {
    List<Clothing> findByStatusOrderByCreatedAtDesc(Integer status);

    List<Clothing> findByCategoryAndStatus(String category, Integer status);

    @Query("SELECT c FROM Clothing c WHERE c.status = 1 AND " +
           "(c.name LIKE %:keyword% OR c.description LIKE %:keyword% OR c.category LIKE %:keyword%)")
    List<Clothing> search(@Param("keyword") String keyword);

    @Query("SELECT DISTINCT c.category FROM Clothing c WHERE c.status = 1")
    List<String> findDistinctCategories();
}
