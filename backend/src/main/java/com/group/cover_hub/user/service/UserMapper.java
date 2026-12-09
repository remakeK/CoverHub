package com.group.cover_hub.user.service;

import com.group.cover_hub.user.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.common.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public ExtendedUserProfileResponse toExtendedUserProfileResponse(
    User user,
            Long coverCount,
            Long viewCount,
            Long likeCount
    ){
        return new ExtendedUserProfileResponse(
                user.getId(),
                user.getName(),
                user.getDescription(),
                getAvatarUrl(user),
                user.getCreatedAt(),
                coverCount,
                viewCount,
                likeCount
        );
    }

    private String getAvatarUrl(User user){
        return user.getPhotoObjectKey() != null
                ? "/api/users/media/" + user.getId() + "/avatar"
                : null;
    }
}
