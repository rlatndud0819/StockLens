package com.marketeye.backendserver.service;

import com.marketeye.backendserver.entity.Portfolio;
import com.marketeye.backendserver.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    public List<Portfolio> findByUserId(Long userId) {
        return portfolioRepository.findByUserId(userId);
    }

    public Portfolio findById(Long id) {
        return portfolioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 포트폴리오입니다. id=" + id));
    }

    public Portfolio findByIdAndUserId(Long id, Long userId) {
        return portfolioRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않거나 접근 권한이 없는 포트폴리오입니다. id=" + id));
    }

    @Transactional
    public Portfolio save(Portfolio portfolio) {
        if (portfolioRepository.existsByUserIdAndName(
                portfolio.getUser().getId(), portfolio.getName())) {
            throw new IllegalStateException("이미 존재하는 포트폴리오 이름입니다. name=" + portfolio.getName());
        }
        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public void deleteById(Long id, Long userId) {
        portfolioRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않거나 접근 권한이 없는 포트폴리오입니다. id=" + id));
        portfolioRepository.deleteById(id);
    }
}
