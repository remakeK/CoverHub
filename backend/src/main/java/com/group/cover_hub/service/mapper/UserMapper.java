package com.group.cover_hub.service.mapper;

import com.group.cover_hub.model.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.model.entity.User;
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
