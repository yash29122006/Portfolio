package com.portfolio.yash.service;

import com.portfolio.yash.dto.PortfolioDto;
import com.portfolio.yash.entity.Portfolio;
import com.portfolio.yash.repository.PortfolioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    // Get portfolio - Cache the result
    @Cacheable(value = "portfolio", key = "'all'")
    public PortfolioDto getPortfolio() {

        System.out.println("Fetching portfolio from PostgreSQL...");

        Portfolio portfolio = portfolioRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Portfolio details not found"
                        ));

        return toDto(portfolio);
    }

    // Update portfolio - Clear cache
    @CacheEvict(value = "portfolio", allEntries = true)
    public PortfolioDto updatePortfolio(PortfolioDto dto) {

        Portfolio portfolio = portfolioRepository.findAll()
                .stream()
                .findFirst()
                .orElseGet(Portfolio::new);

        portfolio.setName(dto.getName());
        portfolio.setSummary(dto.getSummary());

        return toDto(portfolioRepository.save(portfolio));
    }

    private PortfolioDto toDto(Portfolio portfolio) {

        PortfolioDto dto = new PortfolioDto();

        dto.setId(portfolio.getId());
        dto.setName(portfolio.getName());
        dto.setSummary(portfolio.getSummary());

        return dto;
    }
}