package com.portfolio.yash.service;

import com.portfolio.yash.dto.AchievementDto;
import com.portfolio.yash.entity.Achievement;
import com.portfolio.yash.repository.AchievementRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AchievementService {

    private final AchievementRepository repository;

    @Cacheable(value = "achievements", key = "'all'")
    public List<AchievementDto> getAll() {

        System.out.println("Fetching achievements from PostgreSQL...");

        return repository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Cacheable(value = "achievements", key = "'featured'")
    public List<AchievementDto> getFeatured() {

        System.out.println("Fetching featured achievements from PostgreSQL...");

        return repository.findByFeaturedTrueOrderByCreatedAtDesc()
                .stream()
                .limit(3)
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @CacheEvict(value = "achievements", allEntries = true)
    public AchievementDto create(AchievementDto dto) {

        Achievement achievement = new Achievement();

        achievement.setHeading(dto.getHeading());
        achievement.setDescription(dto.getDescription());
        achievement.setFeatured(Boolean.TRUE.equals(dto.getFeatured()));

        return toDto(repository.save(achievement));
    }

    @CacheEvict(value = "achievements", allEntries = true)
    public AchievementDto update(Long id, AchievementDto dto) {

        Achievement achievement = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Achievement not found"));

        achievement.setHeading(dto.getHeading());
        achievement.setDescription(dto.getDescription());
        achievement.setFeatured(Boolean.TRUE.equals(dto.getFeatured()));

        return toDto(repository.save(achievement));
    }

    @CacheEvict(value = "achievements", allEntries = true)
    public void delete(Long id) {

        repository.deleteById(id);
    }

    private AchievementDto toDto(Achievement achievement) {

        AchievementDto dto = new AchievementDto();

        dto.setId(achievement.getId());
        dto.setHeading(achievement.getHeading());
        dto.setDescription(achievement.getDescription());
        dto.setFeatured(achievement.getFeatured());

        return dto;
    }
}