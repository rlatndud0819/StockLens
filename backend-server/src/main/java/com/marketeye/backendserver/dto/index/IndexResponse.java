package com.marketeye.backendserver.dto.index;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class IndexResponse {
    private String market;
    private String name;
    private BigDecimal currentPrice;
    private BigDecimal change;
    private BigDecimal changePercent;
}
