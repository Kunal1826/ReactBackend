package com.react.app.dto;

import com.react.app.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Flat DTO for a Category.
 *
 * We DON'T return the Category entity directly because its @ManyToOne Department
 * field is lazy-loaded. By the time Jackson serializes the response, the JPA
 * session is closed and trying to access category.getDepartment() throws
 * LazyInitializationException ("no Session").
 *
 * Returning a DTO with departmentName as a plain string sidesteps the issue
 * entirely and is also the "correct" pattern — controllers shouldn't leak
 * entities to the outside world.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private String departmentName;

    public static CategoryResponse from(Category c) {
        CategoryResponse r = new CategoryResponse();
        r.id = c.getId();
        r.name = c.getName();
        r.description = c.getDescription();
        r.departmentName = c.getDepartment() != null ? c.getDepartment().getName() : null;
        return r;
    }
}
