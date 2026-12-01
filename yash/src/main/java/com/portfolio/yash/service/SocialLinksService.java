package com.portfolio.yash.service;

import com.portfolio.yash.dto.SocialLinksDto;
import com.portfolio.yash.entity.SocialLinks;
import com.portfolio.yash.repository.SocialLinksRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocialLinksService {

    private final SocialLinksRepository repository;

    // Get social links - Cache the result
    @Cacheable(value = "socialLinks", key = "'all'")
    public SocialLinksDto get() {

        System.out.println("Fetching social links from PostgreSQL...");

        SocialLinks links = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() ->
                        new RuntimeException("Social links not found"));

        return toDto(links);
    }

    // Update social links - Clear cache
    @CacheEvict(value = "socialLinks", allEntries = true)
    public SocialLinksDto update(SocialLinksDto dto) {

        SocialLinks links = repository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Social links not found"));

        links.setGithubUrl(dto.getGithubUrl());
        links.setLinkedinUrl(dto.getLinkedinUrl());
        links.setLeetcodeUrl(dto.getLeetcodeUrl());
        links.setCodolioUrl(dto.getCodolioUrl());

        return toDto(repository.save(links));
    }

    private SocialLinksDto toDto(SocialLinks links) {

        SocialLinksDto dto = new SocialLinksDto();

        dto.setId(links.getId());
        dto.setGithubUrl(links.getGithubUrl());
        dto.setLinkedinUrl(links.getLinkedinUrl());
        dto.setLeetcodeUrl(links.getLeetcodeUrl());
        dto.setCodolioUrl(links.getCodolioUrl());

        return dto;
    }

    public interface SocialLinksRepository
            extends JpaRepository<SocialLinks, Long> {

        Optional<SocialLinks> findFirstByOrderByIdAsc();
    }
}