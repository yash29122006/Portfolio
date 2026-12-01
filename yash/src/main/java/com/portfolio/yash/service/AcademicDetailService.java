package com.portfolio.yash.service;

import com.portfolio.yash.dto.AcademicDetailDto;
import com.portfolio.yash.entity.AcademicDetail;
import com.portfolio.yash.repository.AcademicDetailRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AcademicDetailService {

    private final AcademicDetailRepository repository;

    @Cacheable(value = "academicDetails", key = "'all'")
    public List<AcademicDetailDto> getAll() {

        System.out.println("Fetching academic details from PostgreSQL...");

        return repository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @CacheEvict(value = "academicDetails", allEntries = true)
    public AcademicDetailDto create(AcademicDetailDto dto) {

        AcademicDetail academic = new AcademicDetail();

        academic.setInstitutionName(dto.getInstitutionName());
        academic.setDegree(dto.getDegree());
        academic.setGrade(dto.getGrade());
        academic.setPassingYear(dto.getPassingYear());

        return toDto(repository.save(academic));
    }

    @CacheEvict(value = "academicDetails", allEntries = true)
    public AcademicDetailDto update(Long id, AcademicDetailDto dto) {

        AcademicDetail academic = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Academic detail not found"));

        academic.setInstitutionName(dto.getInstitutionName());
        academic.setDegree(dto.getDegree());
        academic.setGrade(dto.getGrade());
        academic.setPassingYear(dto.getPassingYear());

        return toDto(repository.save(academic));
    }

    @CacheEvict(value = "academicDetails", allEntries = true)
    public void delete(Long id) {

        repository.deleteById(id);
    }

    private AcademicDetailDto toDto(AcademicDetail academic) {

        AcademicDetailDto dto = new AcademicDetailDto();

        dto.setId(academic.getId());
        dto.setInstitutionName(academic.getInstitutionName());
        dto.setDegree(academic.getDegree());
        dto.setGrade(academic.getGrade());
        dto.setPassingYear(academic.getPassingYear());

        return dto;
    }
}