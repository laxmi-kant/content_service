package com.ottnetwork.contentservice.mapper;

import com.ottnetwork.contentservice.dto.CategoryResponse;
import com.ottnetwork.contentservice.dto.ContentResponse;
import com.ottnetwork.contentservice.dto.EpisodeResponse;
import com.ottnetwork.contentservice.dto.SeasonResponse;
import com.ottnetwork.contentservice.dto.TagResponse;
import com.ottnetwork.contentservice.model.Category;
import com.ottnetwork.contentservice.model.Content;
import com.ottnetwork.contentservice.model.Episode;
import com.ottnetwork.contentservice.model.Season;
import com.ottnetwork.contentservice.model.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ContentMapper {

    @Mapping(target = "categories", source = "categories")
    @Mapping(target = "tags", source = "tags")
    ContentResponse toContentResponse(Content content);

    List<ContentResponse> toContentResponseList(List<Content> contents);

    @Mapping(target = "parentCategoryId", source = "parentCategory.id")
    CategoryResponse toCategoryResponse(Category category);

    List<CategoryResponse> toCategoryResponseList(List<Category> categories);
    List<CategoryResponse> toCategoryResponseListFromSet(Set<Category> categories);

    TagResponse toTagResponse(Tag tag);

    List<TagResponse> toTagResponseList(List<Tag> tags);
    List<TagResponse> toTagResponseListFromSet(Set<Tag> tags);

    @Mapping(target = "contentId", source = "content.id")
    @Mapping(target = "episodes", source = "episodes")
    SeasonResponse toSeasonResponse(Season season);

    List<SeasonResponse> toSeasonResponseList(List<Season> seasons);

    @Mapping(target = "seasonId", source = "season.id")
    EpisodeResponse toEpisodeResponse(Episode episode);

    List<EpisodeResponse> toEpisodeResponseList(List<Episode> episodes);
}
