package com.marketeye.backendserver.dto.watchlist;

import com.marketeye.backendserver.entity.Watchlist;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WatchlistResponse {

    private Long id;
    private Long userId;
    private String ticker;
    private String stockName;
    private String market;
    private LocalDateTime createdAt;

    public static WatchlistResponse from(Watchlist watchlist) {
        return WatchlistResponse.builder()
                .id(watchlist.getId())
                .userId(watchlist.getUser().getId())
                .ticker(watchlist.getTicker())
                .stockName(watchlist.getStockName())
                .market(watchlist.getMarket())
                .createdAt(watchlist.getCreatedAt())
                .build();
    }
}
