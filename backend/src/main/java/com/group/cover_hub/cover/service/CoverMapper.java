package com.group.cover_hub.cover.service;

import com.group.cover_hub.cover.dto.response.CoverCreateResponse;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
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
        Map<MediaType, MediaStatus> mediaStatuses =
                new EnumMap<>(MediaType.class);

        for (MediaAsset mediaAsset : cover.getMediaAssets()) {
            mediaStatuses.put(
                    mediaAsset.getMediaType(),
                    mediaAsset.getMediaStatus()
            );
        }

        return new CoverCardResponse(
                cover.getId(),
                cover.getTitle(),
                getThumbnailUrl(cover),
                cover.getStatus(),
                mediaStatuses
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
}
