package com.group.cover_hub.cover.utils;

import com.group.cover_hub.cover.dto.response.CoverCreateResponse;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
import com.group.cover_hub.cover.dto.response.CoverDetailsResponse;
import com.group.cover_hub.cover.dto.response.MyCoverResponse;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class CoverMapper {
    public CoverCardResponse toCoverCardResponse(Cover cover) {
        return new CoverCardResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getCreator().getName(),
                getThumbnailUrl(cover),
                cover.getLikes(),
                cover.getViews(),
                cover.getStatus(),
                toMediaStatuses(cover)
        );
    }

    public CoverDetailsResponse toCoverDetailsResponse(Cover cover) {
        return new CoverDetailsResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getDescription(),
                cover.getCreator().getName(),
                getThumbnailUrl(cover),
                cover.getLikes(),
                cover.getDislikes(),
                cover.getViews(),
                cover.getCategory().getCategoryTitle(),
                cover.getOriginalTrack().getTitle(),
                cover.getOriginalTrack().getOriginalArtist().getName(),
                cover.getYoutubeUrl(),
                cover.getStatus(),
                toMediaStatuses(cover)
        );
    }

    public MyCoverResponse toMyCoverResponse(Cover cover) {
        return new MyCoverResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getCreator().getName(),
                getThumbnailUrl(cover),
                cover.getYoutubeUrl(),
                cover.getLikes(),
                cover.getViews(),
                cover.getStatus(),
                toMediaStatuses(cover)
        );
    }

    public CoverCreateResponse toCoverCreateResponse(Cover cover){
        return new CoverCreateResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getOriginalTrack().getId(),
                cover.getStatus(),
                cover.getCreatedAt()
        );
    }

    private String getThumbnailUrl(Cover cover) {
        return cover.getThumbnailObjectKey() != null
                ? "/api/covers/media/" + cover.getId() + "/thumbnail"
                : null;
    }

    private Map<MediaType, MediaStatus> toMediaStatuses(Cover cover) {
        Map<MediaType, MediaStatus> mediaStatuses =
                new EnumMap<>(MediaType.class);

        for (MediaAsset mediaAsset : cover.getMediaAssets()) {
            mediaStatuses.put(
                    mediaAsset.getMediaType(),
                    mediaAsset.getMediaStatus()
            );
        }

        return mediaStatuses;
    }
}
