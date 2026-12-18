package com.group.cover_hub.user.service;

import com.group.cover_hub.cover.service.CoverStatisticsService;
import com.group.cover_hub.security.service.CurrentUserService;
import com.group.cover_hub.user.dto.request.UpdateProfileInfoRequest;
import com.group.cover_hub.user.dto.response.AccountResponse;
import com.group.cover_hub.user.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.repository.UserRepository;
import com.group.cover_hub.cover.service.CoverService;
import com.group.cover_hub.common.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CrudLookupService crudLookupService;
    private final CoverService coverService;
    private final CurrentUserService currentUserService;
    private final CoverStatisticsService coverStatisticsService;
    private final UserMapper userMapper;

    public List<AccountResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new AccountResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getDescription(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();
    }

    public ExtendedUserProfileResponse getProfileById(Long userId){
        User user = crudLookupService.findUser(userId);
        Long coverCount = coverService.countPublishedCoversByUserId(userId);
        Long viewCount = coverStatisticsService.getAllViews(userId);
        Long likeCount = coverStatisticsService.getAllLikes(userId);

        return userMapper.toExtendedUserProfileResponse(
                user, coverCount, viewCount, likeCount
        );
    }

    @Transactional
    public void updateProfileInfo(UpdateProfileInfoRequest request) {
        Long userId = currentUserService.getCurrentUserId();

        User user = crudLookupService.findUser(userId);

        if (request.name() != null) {
            user.setName(request.name().strip());
        }

        if (request.description() != null) {
            user.setDescription(request.description().strip());
        }
    }
}
