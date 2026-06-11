package com.marketeye.backendserver.repository;

import com.marketeye.backendserver.entity.PortfolioItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {

    List<PortfolioItem> findByPortfolioId(Long portfolioId);

    Optional<PortfolioItem> findByPortfolioIdAndTicker(Long portfolioId, String ticker);

    boolean existsByPortfolioIdAndTicker(Long portfolioId, String ticker);

    void deleteByPortfolioIdAndTicker(Long portfolioId, String ticker);
}
