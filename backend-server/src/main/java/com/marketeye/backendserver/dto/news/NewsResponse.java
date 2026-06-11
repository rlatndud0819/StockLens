package com.marketeye.backendserver.dto.news;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class NewsResponse {
    private String ticker;
    private String stockName;
    private List<NewsArticle> articles;
    private String aiSummary;
}
