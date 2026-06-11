package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.watchlist.WatchlistRequest;
import com.marketeye.backendserver.dto.watchlist.WatchlistResponse;
import com.marketeye.backendserver.entity.User;
import com.marketeye.backendserver.entity.Watchlist;
import com.marketeye.backendserver.service.UserService;
import com.marketeye.backendserver.service.WatchlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<WatchlistResponse>> getWatchlist(@PathVariable Long userId) {
        List<WatchlistResponse> result = watchlistService.findByUserId(userId)
                .stream().map(WatchlistResponse::from).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{ticker}")
    public ResponseEntity<WatchlistResponse> getWatchlistItem(
            @PathVariable Long userId,
            @PathVariable String ticker) {
        return ResponseEntity.ok(
                WatchlistResponse.from(watchlistService.findByUserIdAndTicker(userId, ticker)));
    }

    @PostMapping
    public ResponseEntity<WatchlistResponse> addWatchlistItem(
            @PathVariable Long userId,
            @RequestBody WatchlistRequest request) {
        User user = userService.findById(userId);
        Watchlist watchlist = Watchlist.builder()
                .user(user)
                .ticker(request.getTicker())
                .stockName(request.getStockName())
                .market(request.getMarket())
                .build();
        WatchlistResponse saved = WatchlistResponse.from(watchlistService.save(watchlist));
        return ResponseEntity
                .created(URI.create("/api/users/" + userId + "/watchlist/" + saved.getTicker()))
                .body(saved);
    }

    @DeleteMapping("/{ticker}")
    public ResponseEntity<Void> deleteWatchlistItem(
            @PathVariable Long userId,
            @PathVariable String ticker) {
        watchlistService.deleteByUserIdAndTicker(userId, ticker);
        return ResponseEntity.noContent().build();
    }
}
