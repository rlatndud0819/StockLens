package com.marketeye.backendserver.dto.portfolioitem;

import com.marketeye.backendserver.entity.PortfolioItem;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PortfolioItemResponse {

    private Long id;
    private Long portfolioId;
    private String ticker;
    private String stockName;
    private String market;
    private BigDecimal quantity;
    private BigDecimal avgPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PortfolioItemResponse from(PortfolioItem item) {
        return PortfolioItemResponse.builder()
                .id(item.getId())
                .portfolioId(item.getPortfolio().getId())
                .ticker(item.getTicker())
                .stockName(item.getStockName())
                .market(item.getMarket())
                .quantity(item.getQuantity())
                .avgPrice(item.getAvgPrice())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}
