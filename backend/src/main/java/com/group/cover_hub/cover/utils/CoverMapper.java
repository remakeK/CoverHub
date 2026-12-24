package com.group.cover_hub.cover.utils;

import com.group.cover_hub.cover.dto.response.*;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import org.springframework.stereotype.Component;

import com.group.cover_hub.musicbrainz.util.TrackMapper;
import java.util.EnumMap;
import java.util.Map;

@Component
public class CoverMapper {
    public CoverCardResponse toCoverCardResponse(Cover cover, Boolean currentUserRating) {
        return new CoverCardResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getCreator().getName(),
                getThumbnailUrl(cover),
                cover.getYoutubeUrl(),
                cover.getLikes(),
                cover.getDislikes(),
                currentUserRating,
                cover.getViews(),
                cover.getStatus(),
                toMediaStatuses(cover)
        );
    }

    public CoverDetailsResponse toCoverDetailsResponse(Cover cover, Boolean currentUserRating) {
        return new CoverDetailsResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getDescription(),
                cover.getCreator().getId(),
                cover.getCreator().getName(),
                getThumbnailUrl(cover),
                cover.getLikes(),
                cover.getDislikes(),
                currentUserRating,
                cover.getViews(),
                cover.getCategory().getCategoryTitle(),
                cover.getOriginalTrack().getId(),
                cover.getOriginalTrack().getTitle(),
                TrackMapper.artistsOf(cover.getOriginalTrack()),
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

    public CoverUpdateResponse toCoverUpdateResponse(Cover cover){
        return new CoverUpdateResponse(
                cover.getId(),
                cover.getTitle(),
                cover.getDescription(),
                cover.getCategory().getId(),
                cover.getOriginalTrack().getId()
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
