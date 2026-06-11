package com.marketeye.backendserver.service;

import com.marketeye.backendserver.entity.PortfolioItem;
import com.marketeye.backendserver.repository.PortfolioItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioItemService {

    private final PortfolioItemRepository portfolioItemRepository;

    public List<PortfolioItem> findByPortfolioId(Long portfolioId) {
        return portfolioItemRepository.findByPortfolioId(portfolioId);
    }

    public PortfolioItem findById(Long id) {
        return portfolioItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 종목입니다. id=" + id));
    }

    public PortfolioItem findByPortfolioIdAndTicker(Long portfolioId, String ticker) {
        return portfolioItemRepository.findByPortfolioIdAndTicker(portfolioId, ticker)
                .orElseThrow(() -> new IllegalArgumentException("포트폴리오에 없는 종목입니다. ticker=" + ticker));
    }

    @Transactional
    public PortfolioItem save(PortfolioItem item) {
        if (portfolioItemRepository.existsByPortfolioIdAndTicker(
                item.getPortfolio().getId(), item.getTicker())) {
            throw new IllegalStateException("이미 포트폴리오에 등록된 종목입니다. ticker=" + item.getTicker());
        }
        return portfolioItemRepository.save(item);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!portfolioItemRepository.existsById(id)) {
            throw new IllegalArgumentException("존재하지 않는 종목입니다. id=" + id);
        }
        portfolioItemRepository.deleteById(id);
    }

    @Transactional
    public void deleteByPortfolioIdAndTicker(Long portfolioId, String ticker) {
        if (!portfolioItemRepository.existsByPortfolioIdAndTicker(portfolioId, ticker)) {
            throw new IllegalArgumentException("포트폴리오에 없는 종목입니다. ticker=" + ticker);
        }
        portfolioItemRepository.deleteByPortfolioIdAndTicker(portfolioId, ticker);
    }
}
