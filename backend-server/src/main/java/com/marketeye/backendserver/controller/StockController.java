package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.stock.StockResponse;
import com.marketeye.backendserver.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    @GetMapping("/{ticker}")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable String ticker,
            @RequestParam(defaultValue = "NASDAQ") String market) {
        return ResponseEntity.ok(stockService.getStock(ticker, market));
    }
}
