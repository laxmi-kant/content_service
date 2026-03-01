package com.ottnetwork.contentservice.repository;

import com.ottnetwork.common.enums.ContentStatus;
import com.ottnetwork.common.enums.ContentType;
import com.ottnetwork.contentservice.model.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContentRepository extends JpaRepository<Content, UUID> {

    Optional<Content> findBySlug(String slug);

    Page<Content> findByStatus(ContentStatus status, Pageable pageable);

    Page<Content> findByContentType(ContentType contentType, Pageable pageable);

    List<Content> findByFeaturedTrue();

    @Query("SELECT c FROM Content c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Content> searchByTitle(@Param("query") String query, Pageable pageable);

    @Query("SELECT c FROM Content c JOIN c.categories cat WHERE cat.id = :categoryId")
    Page<Content> findByCategoriesId(@Param("categoryId") UUID categoryId, Pageable pageable);
}
