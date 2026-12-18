package com.group.cover_hub.media.util;

import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.media.dto.other.MediaDownloadResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class MediaMapper {
    public MediaDownloadResource toMediaDownloadResponse(
            InputStream inputStream,
            MediaAsset mediaAsset
    ){
        return new MediaDownloadResource(
                inputStream,
                mediaAsset.getOriginalFileName(),
                mediaAsset.getMimeType(),
                mediaAsset.getFileSize()
        );
    }

}
