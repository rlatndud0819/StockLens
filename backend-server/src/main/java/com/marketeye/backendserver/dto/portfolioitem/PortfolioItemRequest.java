package com.marketeye.backendserver.dto.portfolioitem;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioItemRequest {

    private String ticker;
    private String stockName;
    private String market;
    private BigDecimal quantity;
    private BigDecimal avgPrice;
}
