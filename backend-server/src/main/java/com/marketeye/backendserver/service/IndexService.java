package com.marketeye.backendserver.service;

import com.marketeye.backendserver.dto.index.IndexResponse;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class IndexService {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MS = 5000;

    private static final Map<String, String> MARKET_NAMES = Map.of(
            "KOSPI",  "코스피",
            "KOSDAQ", "코스닥",
            "DJI",    "다우존스",
            "NASDAQ", "나스닥"
    );

    public List<IndexResponse> getAllIndices() {
        return List.of(
                crawlKorean("KOSPI"),
                crawlKorean("KOSDAQ"),
                crawlWorld("DJI",    "DJI@DJI"),
                crawlWorld("NASDAQ", "NAS@IXIC")
        );
    }

    public IndexResponse getIndex(String market) {
        return switch (market.toUpperCase()) {
            case "KOSPI"  -> crawlKorean("KOSPI");
            case "KOSDAQ" -> crawlKorean("KOSDAQ");
            case "DJI"    -> crawlWorld("DJI",    "DJI@DJI");
            case "NASDAQ" -> crawlWorld("NASDAQ", "NAS@IXIC");
            default -> throw new IllegalArgumentException("지원하지 않는 지수입니다: " + market);
        };
    }

    // ── 국내 지수: 네이버 금융 (서버사이드 렌더링) ───────────────────────────

    private IndexResponse crawlKorean(String market) {
        String url = "https://finance.naver.com/sise/sise_index.naver?code=" + market;
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .get();

            Element currentEl       = doc.selectFirst("em#now_value");
            Element changeAndRateEl = doc.selectFirst("span#change_value_and_rate");

            BigDecimal price     = parseNumber(currentEl);
            BigDecimal changePct = changeAndRateEl != null
                    ? parsePercentFromText(changeAndRateEl.text())
                    : BigDecimal.ZERO;
            BigDecimal changeAbs = parseNumber(
                    changeAndRateEl != null ? changeAndRateEl.children().first() : null);
            BigDecimal change    = changePct.compareTo(BigDecimal.ZERO) < 0
                    ? changeAbs.negate()
                    : changeAbs;

            return IndexResponse.builder()
                    .market(market)
                    .name(MARKET_NAMES.get(market))
                    .currentPrice(price)
                    .change(change)
                    .changePercent(changePct)
                    .build();

        } catch (Exception e) {
            log.error("[Index] {} 크롤링 실패: {}", market, e.getMessage());
            throw new IllegalStateException(market + " 지수 조회 중 오류가 발생했습니다.");
        }
    }

    // ── 해외 지수: 네이버 금융 world 페이지 (서버사이드 렌더링) ─────────────

    private IndexResponse crawlWorld(String market, String symbol) {
        String url = "https://finance.naver.com/world/sise.naver?symbol=" + symbol;
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .get();

            Element currentEl = doc.selectFirst("p.no_today em");
            Elements changeEls = doc.select("p.no_exday em");

            Element changeEl    = changeEls.size() > 0 ? changeEls.get(0) : null;
            Element changePctEl = changeEls.size() > 1 ? changeEls.get(1) : null;

            BigDecimal price     = parseRawNumber(currentEl);
            BigDecimal changeAbs = parseRawNumber(changeEl);
            BigDecimal changePct = parseRawNumber(changePctEl);

            // no_down 클래스가 있으면 하락 → 음수 적용
            boolean isDown = changeEl != null && changeEl.hasClass("no_down");
            BigDecimal change    = isDown ? changeAbs.negate() : changeAbs;
            BigDecimal changePercent = isDown ? changePct.negate() : changePct;

            return IndexResponse.builder()
                    .market(market)
                    .name(MARKET_NAMES.get(market))
                    .currentPrice(price)
                    .change(change)
                    .changePercent(changePercent)
                    .build();

        } catch (Exception e) {
            log.error("[Index] {} 크롤링 실패: {}", market, e.getMessage());
            throw new IllegalStateException(market + " 지수 조회 중 오류가 발생했습니다.");
        }
    }

    // ── 파싱 유틸 ────────────────────────────────────────────────────────────

    // 국내: em, span 텍스트 직접 파싱
    private BigDecimal parseNumber(Element el) {
        if (el == null) return BigDecimal.ZERO;
        String text = el.text().replaceAll("[^0-9.]", "").trim();
        if (text.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // 해외: p.no_today em / p.no_exday em — [^0-9.] 제거 후 파싱
    private BigDecimal parseRawNumber(Element el) {
        if (el == null) return BigDecimal.ZERO;
        String text = el.text().replaceAll("[^0-9.]", "").trim();
        if (text.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static final Pattern PERCENT_PATTERN = Pattern.compile("([+\\-]?\\d+\\.\\d+)%");

    private BigDecimal parsePercentFromText(String text) {
        if (text == null || text.isBlank()) return BigDecimal.ZERO;
        Matcher m = PERCENT_PATTERN.matcher(text);
        if (m.find()) {
            try {
                return new BigDecimal(m.group(1)).setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                return BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }
}
