package com.marketeye.backendserver.service;

import com.marketeye.backendserver.dto.news.NewsArticle;
import com.marketeye.backendserver.dto.news.NewsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NewsService {

    private static final String NAVER_NEWS_URL = "https://openapi.naver.com/v1/search/news.json";
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={key}";
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");

    @Value("${spring.security.oauth2.client.registration.naver.client-id}")
    private String naverClientId;

    @Value("${spring.security.oauth2.client.registration.naver.client-secret}")
    private String naverClientSecret;

    @Value("${gemini.api-key}")
    private String geminiApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public NewsResponse getNewsSummary(String ticker, String stockName) {
        List<NewsArticle> articles = fetchNaverNews(stockName);
        String aiSummary = summarizeWithGemini(stockName, articles);

        return NewsResponse.builder()
                .ticker(ticker)
                .stockName(stockName)
                .articles(articles)
                .aiSummary(aiSummary)
                .build();
    }

    @SuppressWarnings("unchecked")
    private List<NewsArticle> fetchNaverNews(String stockName) {
        URI uri = UriComponentsBuilder.fromHttpUrl(NAVER_NEWS_URL)
                .queryParam("query", "{query}")
                .queryParam("display", 5)
                .queryParam("sort", "sim")
                .encode()
                .buildAndExpand(stockName + " 주식")
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Naver-Client-Id", naverClientId);
        headers.set("X-Naver-Client-Secret", naverClientSecret);

        ResponseEntity<Map> response = restTemplate.exchange(
                uri, HttpMethod.GET, new HttpEntity<>(headers), Map.class);

        if (response.getBody() == null) {
            throw new IllegalStateException("네이버 뉴스 API 응답이 비어있습니다.");
        }

        List<Map<String, String>> items = (List<Map<String, String>>) response.getBody().get("items");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("'" + stockName + "'에 대한 뉴스를 찾을 수 없습니다.");
        }

        return items.stream()
                .map(item -> NewsArticle.builder()
                        .title(stripHtml(item.get("title")))
                        .description(stripHtml(urlDecode(item.get("description"))))
                        .link(item.get("link"))
                        .pubDate(item.get("pubDate"))
                        .build())
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private String summarizeWithGemini(String stockName, List<NewsArticle> articles) {
        String newsText = articles.stream()
                .map(a -> "제목: " + a.getTitle() + "\n내용: " + a.getDescription())
                .collect(Collectors.joining("\n\n"));

        String prompt = String.format(
                "다음은 '%s' 관련 최신 뉴스 %d건입니다.\n\n%s\n\n" +
                "위 뉴스들을 바탕으로 투자자가 이해하기 쉬운 한국어로 3~5문장 요약해주세요. " +
                "종목의 현재 이슈와 투자 포인트를 중심으로 설명해주세요.",
                stockName, articles.size(), newsText);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map> response = restTemplate.exchange(
                GEMINI_URL, HttpMethod.POST,
                new HttpEntity<>(requestBody, headers),
                Map.class, geminiApiKey);

        if (response.getBody() == null) {
            log.warn("[News] Gemini API 응답이 비어있습니다.");
            return "AI 요약을 생성할 수 없습니다.";
        }

        try {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            return (String) parts.get(0).get("text");
        } catch (Exception e) {
            log.warn("[News] Gemini 응답 파싱 실패: {}", e.getMessage());
            return "AI 요약을 생성할 수 없습니다.";
        }
    }

    private String stripHtml(String text) {
        if (text == null) return "";
        return HTML_TAG.matcher(text).replaceAll("").trim();
    }

    private String urlDecode(String text) {
        if (text == null) return "";
        try {
            return URLDecoder.decode(text, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return text;
        }
    }
}
