package com.react.app.service;

import com.react.app.dto.CategoryResponse;
import com.react.app.entity.Department;
import com.react.app.entity.Location;
import com.react.app.repository.CategoryRepository;
import com.react.app.repository.DepartmentRepository;
import com.react.app.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LookupService {

    private final LocationRepository locationRepository;
    private final CategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;

    public List<Location> getLocations() {
        return locationRepository.findAll();
    }

    /**
     * Converts entities to DTOs while the JPA session is still open
     * (that's what @Transactional gives us).
     * Without the transaction, calling category.getDepartment() would fail
     * because Hibernate has already closed the session by the time Jackson
     * tries to serialize the response.
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }
}
