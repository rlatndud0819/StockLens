package com.marketeye.backendserver.dto.watchlist;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WatchlistRequest {

    private String ticker;
    private String stockName;
    private String market;
}
