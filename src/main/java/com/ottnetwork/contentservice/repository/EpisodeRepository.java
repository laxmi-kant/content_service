package com.ottnetwork.contentservice.repository;

import com.ottnetwork.contentservice.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EpisodeRepository extends JpaRepository<Episode, UUID> {

    List<Episode> findBySeasonIdOrderByEpisodeNumber(UUID seasonId);

    List<Episode> findBySeasonContentId(UUID contentId);
}
