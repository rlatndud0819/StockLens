package com.marketeye.backendserver.security.oauth2;

import com.marketeye.backendserver.entity.User;
import com.marketeye.backendserver.repository.UserRepository;
import java.util.Objects;
import com.marketeye.backendserver.security.UserPrincipal;
import com.marketeye.backendserver.security.oauth2.userinfo.OAuth2UserInfo;
import com.marketeye.backendserver.security.oauth2.userinfo.OAuth2UserInfoFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.of(provider, oAuth2User.getAttributes());

        User user = userRepository.findByProviderAndProviderId(provider, userInfo.getId())
                .map(existing -> updateUser(existing, userInfo))
                .orElseGet(() -> registerUser(provider, userInfo));

        return UserPrincipal.from(user, oAuth2User.getAttributes());
    }

    private User registerUser(String provider, OAuth2UserInfo userInfo) {
        User user = User.builder()
                .email(userInfo.getEmail())
                .name(userInfo.getName())
                .provider(provider)
                .providerId(userInfo.getId())
                .profileImageUrl(userInfo.getProfileImageUrl())
                .build();
        return userRepository.save(user);
    }

    private User updateUser(User user, OAuth2UserInfo userInfo) {
        boolean changed = false;

        String newName = userInfo.getName();
        if (newName != null && !Objects.equals(user.getName(), newName)) {
            user.updateName(newName);
            changed = true;
        }

        String newImageUrl = userInfo.getProfileImageUrl();
        if (!Objects.equals(user.getProfileImageUrl(), newImageUrl)) {
            user.updateProfileImageUrl(newImageUrl);
            changed = true;
        }

        return changed ? userRepository.save(user) : user;
    }
}
