package com.ottnetwork.contentservice.repository;

import com.ottnetwork.contentservice.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findBySlug(String slug);

    List<Category> findByParentCategoryIsNull();

    List<Category> findByActiveTrue();
}
