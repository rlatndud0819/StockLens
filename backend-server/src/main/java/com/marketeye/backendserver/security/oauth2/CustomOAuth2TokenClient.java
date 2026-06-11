package com.marketeye.backendserver.security.oauth2;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.endpoint.DefaultAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class CustomOAuth2TokenClient implements OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> {

    private final DefaultAuthorizationCodeTokenResponseClient defaultClient =
            new DefaultAuthorizationCodeTokenResponseClient();
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public OAuth2AccessTokenResponse getTokenResponse(OAuth2AuthorizationCodeGrantRequest request) {
        String provider = request.getClientRegistration().getRegistrationId();
        if ("naver".equals(provider)) {
            return getNaverTokenResponse(request);
        }
        return defaultClient.getTokenResponse(request);
    }

    private OAuth2AccessTokenResponse getNaverTokenResponse(OAuth2AuthorizationCodeGrantRequest request) {
        var clientReg = request.getClientRegistration();
        var authExchange = request.getAuthorizationExchange();

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("code", authExchange.getAuthorizationResponse().getCode());
        params.add("redirect_uri", authExchange.getAuthorizationRequest().getRedirectUri());
        params.add("client_id", clientReg.getClientId());
        params.add("client_secret", clientReg.getClientSecret());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.ALL));

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    clientReg.getProviderDetails().getTokenUri(),
                    new HttpEntity<>(params, headers),
                    String.class
            );

            // 실제 응답 항상 출력 (에러 분석용)
            log.info("[Naver] 토큰 응답 body: {}", response.getBody());

            Map<String, Object> tokenMap = objectMapper.readValue(
                    response.getBody(), new TypeReference<>() {});

            // 네이버 에러 응답 체크: { "error": "024", "error_description": "..." }
            if (tokenMap.containsKey("error")) {
                String error = String.valueOf(tokenMap.get("error"));
                String errorDesc = String.valueOf(tokenMap.get("error_description"));
                log.error("[Naver] 토큰 에러 응답 - error: {}, description: {}", error, errorDesc);
                throw new OAuth2AuthorizationException(
                        new OAuth2Error(error, errorDesc, null));
            }

            return buildTokenResponse(tokenMap);

        } catch (OAuth2AuthorizationException e) {
            throw e;
        } catch (Exception e) {
            log.error("[Naver] 토큰 처리 예외: {}", e.getMessage());
            throw new OAuth2AuthorizationException(
                    new OAuth2Error("invalid_token_response",
                            "네이버 토큰 응답 처리 실패: " + e.getMessage(), null));
        }
    }

    private OAuth2AccessTokenResponse buildTokenResponse(Map<String, Object> tokenMap) {
        String accessToken = (String) tokenMap.get("access_token");

        if (accessToken == null || accessToken.isBlank()) {
            log.error("[Naver] access_token 없음. 전체 응답: {}", tokenMap);
            throw new OAuth2AuthorizationException(
                    new OAuth2Error("invalid_token_response",
                            "네이버 응답에 access_token이 없습니다.", null));
        }

        String refreshToken = (String) tokenMap.get("refresh_token");

        long expiresIn = 0;
        Object expiresInObj = tokenMap.get("expires_in");
        if (expiresInObj instanceof String s) {
            expiresIn = Long.parseLong(s);
        } else if (expiresInObj instanceof Number n) {
            expiresIn = n.longValue();
        }

        return OAuth2AccessTokenResponse.withToken(accessToken)
                .tokenType(OAuth2AccessToken.TokenType.BEARER)
                .expiresIn(expiresIn)
                .refreshToken(refreshToken)
                .build();
    }
}
