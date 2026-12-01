package com.portfolio.yash.service;

import com.portfolio.yash.dto.SkillDto;
import com.portfolio.yash.entity.Skill;
import com.portfolio.yash.repository.SkillRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository repository;

    // Get all skills - Cache the result
    @Cacheable(value = "skills", key = "'all'")
    public List<SkillDto> getAll() {

        System.out.println("Fetching skills from PostgreSQL...");

        return repository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // Create skill - Clear cache
    @CacheEvict(value = "skills", allEntries = true)
    public SkillDto create(SkillDto dto) {

        Skill skill = new Skill();

        skill.setName(dto.getName());
        skill.setCategory(dto.getCategory());

        return toDto(repository.save(skill));
    }

    // Update skill - Clear cache
    @CacheEvict(value = "skills", allEntries = true)
    public SkillDto update(Long id, SkillDto dto) {

        Skill skill = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setName(dto.getName());
        skill.setCategory(dto.getCategory());

        return toDto(repository.save(skill));
    }

    // Delete skill - Clear cache
    @CacheEvict(value = "skills", allEntries = true)
    public void delete(Long id) {

        repository.deleteById(id);
    }

    private SkillDto toDto(Skill skill) {

        SkillDto dto = new SkillDto();

        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setCategory(skill.getCategory());

        return dto;
    }
}