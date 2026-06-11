package com.marketeye.backendserver.service;

import com.marketeye.backendserver.dto.stock.StockResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Set;

// Alpha Vantage → Finnhub으로 교체
// Alpha Vantage 코드는 아래 주석으로 보존
//
// private static final String ALPHA_VANTAGE_URL =
//         "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol={symbol}&apikey={apikey}";
//
// @Value("${alpha-vantage.api-key}")
// private String alphaVantageApiKey;
//
// @SuppressWarnings("unchecked")
// private StockResponse fetchFromAlphaVantage(String ticker, String market) {
//     Exception lastException = null;
//     for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
//         try {
//             Map<String, Object> body = restTemplate.getForObject(
//                     ALPHA_VANTAGE_URL, Map.class, ticker.toUpperCase(), alphaVantageApiKey);
//             if (body == null) throw new IllegalStateException("Alpha Vantage 응답이 비어있습니다.");
//             if (body.containsKey("Information")) throw new IllegalStateException("API 호출 한도를 초과했습니다: " + body.get("Information"));
//             if (body.containsKey("Error Message")) throw new IllegalArgumentException("종목을 찾을 수 없습니다: " + ticker);
//             Map<String, String> quote = (Map<String, String>) body.get("Global Quote");
//             if (quote == null || quote.isEmpty()) throw new IllegalArgumentException("종목을 찾을 수 없습니다: " + ticker);
//             BigDecimal price = new BigDecimal(quote.get("05. price"));
//             BigDecimal previousClose = new BigDecimal(quote.get("08. previous close"));
//             BigDecimal change = new BigDecimal(quote.get("09. change"));
//             String changePercentRaw = quote.get("10. change percent").replace("%", "").trim();
//             BigDecimal changePercent = new BigDecimal(changePercentRaw);
//             return StockResponse.builder()
//                     .ticker(ticker.toUpperCase()).stockName(ticker.toUpperCase()).market(market.toUpperCase())
//                     .currentPrice(price).previousClose(previousClose).change(change)
//                     .changePercent(changePercent).currency("USD").build();
//         } catch (IllegalArgumentException e) { throw e;
//         } catch (Exception e) {
//             lastException = e;
//             log.warn("[Stock] Alpha Vantage 조회 실패 (시도 {}/{}) - ticker: {}, error: {}", attempt, MAX_RETRY, ticker, e.getMessage());
//             if (attempt < MAX_RETRY) { try { Thread.sleep(RETRY_DELAY_MS * attempt); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; } }
//         }
//     }
//     log.error("[Stock] Alpha Vantage 조회 최종 실패 - ticker: {}", ticker);
//     throw new IllegalStateException("주식 시세 조회 중 오류가 발생했습니다: " + lastException.getMessage());
// }

@Slf4j
@Service
public class StockService {

    private static final String FINNHUB_URL =
            "https://finnhub.io/api/v1/quote?symbol={symbol}&token={token}";

    private static final Set<String> KOREAN_MARKETS = Set.of("KOSPI", "KOSDAQ");
    private static final int MAX_RETRY = 3;
    private static final long RETRY_DELAY_MS = 1000;

    @Value("${finnhub.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public StockResponse getStock(String ticker, String market) {
        if (KOREAN_MARKETS.contains(market.toUpperCase())) {
            throw new UnsupportedOperationException("한국 주식 시세는 준비 중입니다.");
        }
        return fetchFromFinnhub(ticker, market);
    }

    @SuppressWarnings("unchecked")
    private StockResponse fetchFromFinnhub(String ticker, String market) {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
            try {
                Map<String, Object> body = restTemplate.getForObject(
                        FINNHUB_URL, Map.class, ticker, apiKey);

                if (body == null) {
                    throw new IllegalStateException("Finnhub 응답이 비어있습니다.");
                }

                // c: 현재가, pc: 전일 종가, d: 변동, dp: 변동률(%)
                Number currentPriceRaw = (Number) body.get("c");
                Number previousCloseRaw = (Number) body.get("pc");
                Number changeRaw = (Number) body.get("d");
                Number changePercentRaw = (Number) body.get("dp");

                if (currentPriceRaw == null || currentPriceRaw.doubleValue() == 0) {
                    throw new IllegalArgumentException("종목을 찾을 수 없습니다: " + ticker);
                }

                BigDecimal currentPrice = toBigDecimal(currentPriceRaw);
                BigDecimal previousClose = toBigDecimal(previousCloseRaw);
                BigDecimal change = toBigDecimal(changeRaw);
                BigDecimal changePercent = toBigDecimal(changePercentRaw);

                return StockResponse.builder()
                        .ticker(ticker)
                        .stockName(ticker)
                        .market(market.toUpperCase())
                        .currentPrice(currentPrice)
                        .previousClose(previousClose)
                        .change(change)
                        .changePercent(changePercent)
                        .currency("USD")
                        .build();

            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                lastException = e;
                log.warn("[Stock] Finnhub 조회 실패 (시도 {}/{}) - ticker: {}, error: {}",
                        attempt, MAX_RETRY, ticker, e.getMessage());

                if (attempt < MAX_RETRY) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        log.error("[Stock] Finnhub 조회 최종 실패 - ticker: {}", ticker);
        throw new IllegalStateException("주식 시세 조회 중 오류가 발생했습니다: " + lastException.getMessage());
    }

    private BigDecimal toBigDecimal(Number value) {
        if (value == null) return BigDecimal.ZERO;
        return BigDecimal.valueOf(value.doubleValue()).setScale(2, RoundingMode.HALF_UP);
    }
}
