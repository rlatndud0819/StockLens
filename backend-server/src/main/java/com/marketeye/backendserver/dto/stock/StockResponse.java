package com.marketeye.backendserver.dto.stock;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class StockResponse {
    private String ticker;
    private String stockName;
    private String market;
    private BigDecimal currentPrice;
    private BigDecimal previousClose;
    private BigDecimal change;
    private BigDecimal changePercent;
    private String currency;
}
