package com.react.app.dto;

import com.react.app.entity.Issue;
import com.react.app.entity.Location;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueResponse {

    private Long id;
    private String ticketNumber;
    private String title;
    private String description;
    private String status;
    private String resolutionNote;

    private String categoryName;
    private String departmentName;    // auto-derived from category

    private String reporterName;

    // Location fields flattened for easy display
    private String building;
    private String floor;
    private String wing;
    private String odc;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    /** Convert an Issue entity to its response DTO. */
    public static IssueResponse from(Issue i) {
        IssueResponse r = new IssueResponse();
        r.id = i.getId();
        r.ticketNumber = i.getTicketNumber();
        r.title = i.getTitle();
        r.description = i.getDescription();
        r.status = i.getStatus();
        r.resolutionNote = i.getResolutionNote();

        if (i.getCategory() != null) {
            r.categoryName = i.getCategory().getName();
            if (i.getCategory().getDepartment() != null) {
                r.departmentName = i.getCategory().getDepartment().getName();
            }
        }

        r.reporterName = i.getReporter() != null ? i.getReporter().getName() : null;

        Location loc = i.getLocation();
        if (loc != null) {
            r.building = loc.getBuilding();
            r.floor    = loc.getFloor();
            r.wing     = loc.getWing();
            r.odc      = loc.getOdc();
        }

        r.createdAt = i.getCreatedAt();
        r.updatedAt = i.getUpdatedAt();
        r.resolvedAt = i.getResolvedAt();
        return r;
    }
}
