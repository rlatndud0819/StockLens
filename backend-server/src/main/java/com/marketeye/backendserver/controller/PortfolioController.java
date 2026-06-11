package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.portfolio.PortfolioRequest;
import com.marketeye.backendserver.dto.portfolio.PortfolioResponse;
import com.marketeye.backendserver.entity.Portfolio;
import com.marketeye.backendserver.entity.User;
import com.marketeye.backendserver.service.PortfolioService;
import com.marketeye.backendserver.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<PortfolioResponse>> getPortfolios(@PathVariable Long userId) {
        List<PortfolioResponse> result = portfolioService.findByUserId(userId)
                .stream().map(PortfolioResponse::from).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{portfolioId}")
    public ResponseEntity<PortfolioResponse> getPortfolio(
            @PathVariable Long userId,
            @PathVariable Long portfolioId) {
        return ResponseEntity.ok(
                PortfolioResponse.from(portfolioService.findByIdAndUserId(portfolioId, userId)));
    }

    @PostMapping
    public ResponseEntity<PortfolioResponse> createPortfolio(
            @PathVariable Long userId,
            @RequestBody PortfolioRequest request) {
        User user = userService.findById(userId);
        Portfolio portfolio = Portfolio.builder()
                .user(user)
                .name(request.getName())
                .build();
        PortfolioResponse saved = PortfolioResponse.from(portfolioService.save(portfolio));
        return ResponseEntity
                .created(URI.create("/api/users/" + userId + "/portfolios/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/{portfolioId}")
    public ResponseEntity<Void> deletePortfolio(
            @PathVariable Long userId,
            @PathVariable Long portfolioId) {
        portfolioService.deleteById(portfolioId, userId);
        return ResponseEntity.noContent().build();
    }
}
