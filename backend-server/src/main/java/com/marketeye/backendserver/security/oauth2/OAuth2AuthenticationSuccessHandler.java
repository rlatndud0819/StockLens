package com.marketeye.backendserver.security.oauth2;

import com.marketeye.backendserver.security.JwtTokenProvider;
import com.marketeye.backendserver.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.oauth2.authorized-redirect-uris}")
    private String authorizedRedirectUrisRaw;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String accessToken = jwtTokenProvider.createAccessToken(principal.getId());
        String refreshToken = jwtTokenProvider.createRefreshToken(principal.getId());

        String redirectUri = resolveRedirectUri(request);
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build().toUriString();

        log.info("OAuth2 로그인 성공 - userId: {}, provider redirect", principal.getId());
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String resolveRedirectUri(HttpServletRequest request) {
        List<String> authorizedUris = Arrays.asList(authorizedRedirectUrisRaw.split(","));
        String requestedUri = request.getParameter("redirect_uri");
        if (requestedUri != null) {
            boolean isAuthorized = authorizedUris.stream()
                    .anyMatch(uri -> uri.trim().equalsIgnoreCase(requestedUri));
            if (isAuthorized) {
                return requestedUri;
            }
        }
        return authorizedUris.get(0).trim();
    }
}
