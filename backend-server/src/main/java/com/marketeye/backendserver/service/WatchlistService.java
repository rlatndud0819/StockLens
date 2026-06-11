package com.marketeye.backendserver.service;

import com.marketeye.backendserver.entity.Watchlist;
import com.marketeye.backendserver.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;

    public List<Watchlist> findByUserId(Long userId) {
        return watchlistRepository.findByUserId(userId);
    }

    public Watchlist findByUserIdAndTicker(Long userId, String ticker) {
        return watchlistRepository.findByUserIdAndTicker(userId, ticker)
                .orElseThrow(() -> new IllegalArgumentException("관심종목에 없는 종목입니다. ticker=" + ticker));
    }

    public boolean existsByUserIdAndTicker(Long userId, String ticker) {
        return watchlistRepository.existsByUserIdAndTicker(userId, ticker);
    }

    @Transactional
    public Watchlist save(Watchlist watchlist) {
        if (watchlistRepository.existsByUserIdAndTicker(
                watchlist.getUser().getId(), watchlist.getTicker())) {
            throw new IllegalStateException("이미 관심종목에 등록된 종목입니다. ticker=" + watchlist.getTicker());
        }
        return watchlistRepository.save(watchlist);
    }

    @Transactional
    public void deleteByUserIdAndTicker(Long userId, String ticker) {
        if (!watchlistRepository.existsByUserIdAndTicker(userId, ticker)) {
            throw new IllegalArgumentException("관심종목에 없는 종목입니다. ticker=" + ticker);
        }
        watchlistRepository.deleteByUserIdAndTicker(userId, ticker);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!watchlistRepository.existsById(id)) {
            throw new IllegalArgumentException("존재하지 않는 관심종목입니다. id=" + id);
        }
        watchlistRepository.deleteById(id);
    }
}
