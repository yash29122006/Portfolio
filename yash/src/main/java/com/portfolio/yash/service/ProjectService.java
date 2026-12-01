package com.portfolio.yash.service;

import com.portfolio.yash.dto.ProjectDto;
import com.portfolio.yash.entity.Project;
import com.portfolio.yash.repository.ProjectRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository repository;

    // Get all projects - Cache the result
    @Cacheable(value = "projects", key = "'all'")
    public List<ProjectDto> getAll() {

        System.out.println("Fetching all projects from PostgreSQL...");

        return repository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // Get featured projects - Cache the result separately
    @Cacheable(value = "projects", key = "'featured'")
    public List<ProjectDto> getFeatured() {

        System.out.println("Fetching featured projects from PostgreSQL...");

        return repository.findByFeaturedTrueOrderByCreatedAtDesc()
                .stream()
                .limit(3)
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // Create project - Clear cache
    @CacheEvict(value = "projects", allEntries = true)
    public ProjectDto create(ProjectDto dto) {

        Project project = new Project();

        project.setName(dto.getName());
        project.setTechStack(dto.getTechStack());
        project.setDescription(dto.getDescription());
        project.setGithubLink(dto.getGithubLink());
        project.setLiveLink(dto.getLiveLink());
        project.setFeatured(Boolean.TRUE.equals(dto.getFeatured()));

        return toDto(repository.save(project));
    }

    // Update project - Clear cache
    @CacheEvict(value = "projects", allEntries = true)
    public ProjectDto update(Long id, ProjectDto dto) {

        Project project = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        project.setName(dto.getName());
        project.setTechStack(dto.getTechStack());
        project.setDescription(dto.getDescription());
        project.setGithubLink(dto.getGithubLink());
        project.setLiveLink(dto.getLiveLink());
        project.setFeatured(Boolean.TRUE.equals(dto.getFeatured()));

        return toDto(repository.save(project));
    }

    // Delete project - Clear cache
    @CacheEvict(value = "projects", allEntries = true)
    public void delete(Long id) {

        repository.deleteById(id);
    }

    private ProjectDto toDto(Project project) {

        ProjectDto dto = new ProjectDto();

        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setTechStack(project.getTechStack());
        dto.setDescription(project.getDescription());
        dto.setGithubLink(project.getGithubLink());
        dto.setLiveLink(project.getLiveLink());
        dto.setFeatured(project.getFeatured());

        return dto;
    }
}