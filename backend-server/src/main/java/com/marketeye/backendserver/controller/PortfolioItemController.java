package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.portfolioitem.PortfolioItemRequest;
import com.marketeye.backendserver.dto.portfolioitem.PortfolioItemResponse;
import com.marketeye.backendserver.entity.Portfolio;
import com.marketeye.backendserver.entity.PortfolioItem;
import com.marketeye.backendserver.service.PortfolioItemService;
import com.marketeye.backendserver.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/portfolios/{portfolioId}/items")
public class PortfolioItemController {

    private final PortfolioItemService portfolioItemService;
    private final PortfolioService portfolioService;

    @GetMapping
    public ResponseEntity<List<PortfolioItemResponse>> getItems(@PathVariable Long portfolioId) {
        List<PortfolioItemResponse> result = portfolioItemService.findByPortfolioId(portfolioId)
                .stream().map(PortfolioItemResponse::from).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<PortfolioItemResponse> getItem(
            @PathVariable Long portfolioId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(PortfolioItemResponse.from(portfolioItemService.findById(itemId)));
    }

    @PostMapping
    public ResponseEntity<PortfolioItemResponse> addItem(
            @PathVariable Long portfolioId,
            @RequestBody PortfolioItemRequest request) {
        Portfolio portfolio = portfolioService.findById(portfolioId);
        PortfolioItem item = PortfolioItem.builder()
                .portfolio(portfolio)
                .ticker(request.getTicker())
                .stockName(request.getStockName())
                .market(request.getMarket())
                .quantity(request.getQuantity())
                .avgPrice(request.getAvgPrice())
                .build();
        PortfolioItemResponse saved = PortfolioItemResponse.from(portfolioItemService.save(item));
        return ResponseEntity
                .created(URI.create("/api/portfolios/" + portfolioId + "/items/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long portfolioId,
            @PathVariable Long itemId) {
        portfolioItemService.deleteById(itemId);
        return ResponseEntity.noContent().build();
    }
}
