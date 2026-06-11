package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.news.NewsResponse;
import com.marketeye.backendserver.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    @GetMapping("/{ticker}")
    public ResponseEntity<NewsResponse> getNews(
            @PathVariable String ticker,
            @RequestParam String stockName) {
        return ResponseEntity.ok(newsService.getNewsSummary(ticker, stockName));
    }
}
