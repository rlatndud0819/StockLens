package com.marketeye.backendserver.dto.news;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NewsArticle {
    private String title;
    private String description;
    private String link;
    private String pubDate;
}
