package com.group.cover_hub.common.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProcessingType {
    VIDEO_HLS("video-to-hls.sh", true),
    AUDIO_HLS("audio-to-hls.sh", true),
    COVER_THUMBNAIL("image-to-thumbnail.sh", false),
    USER_AVATAR("image-to-avatar.sh", false);

    private final String scriptName;
    private final boolean directoryOutput;
}
