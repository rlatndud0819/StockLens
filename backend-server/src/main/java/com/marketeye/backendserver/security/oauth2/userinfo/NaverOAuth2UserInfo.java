package com.marketeye.backendserver.security.oauth2.userinfo;

import java.util.Map;

public class NaverOAuth2UserInfo extends OAuth2UserInfo {

    // 네이버는 user-name-attribute: response 이므로 attributes = { response: { id, name, email } }
    @SuppressWarnings("unchecked")
    public NaverOAuth2UserInfo(Map<String, Object> attributes) {
        super((Map<String, Object>) validateResponse(attributes));
    }

    private static Object validateResponse(Map<String, Object> attributes) {
        Object response = attributes.get("response");
        if (response == null) {
            throw new IllegalArgumentException("Naver OAuth2 응답에 response 필드가 없습니다.");
        }
        return response;
    }

    @Override
    public String getId() {
        return (String) attributes.get("id");
    }

    @Override
    public String getName() {
        return (String) attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    @Override
    public String getProfileImageUrl() {
        return (String) attributes.get("profile_image");
    }
}
