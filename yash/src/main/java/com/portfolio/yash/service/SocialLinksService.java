package com.portfolio.yash.service;

import com.portfolio.yash.dto.SocialLinksDto;
import com.portfolio.yash.entity.SocialLinks;
import com.portfolio.yash.repository.SocialLinksRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SocialLinksService {

    private final SocialLinksRepository repository;

    @Cacheable(value = "socialLinks", key = "'all'")
    public SocialLinksDto get() {

        System.out.println("Fetching social links from PostgreSQL...");

        SocialLinks links = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Social links not found"
                        ));

        return toDto(links);
    }

    @CacheEvict(value = "socialLinks", allEntries = true)
    public SocialLinksDto update(SocialLinksDto dto) {

        SocialLinks links = repository.findFirstByOrderByIdAsc()
                .orElseGet(SocialLinks::new);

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
}