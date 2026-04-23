package com.react.app.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * A single row represents one physical location in the office.
 * Example: building=Tower A, floor=2, wing=North, odc=ODC-101.
 *
 * We combined what used to be four separate tables (buildings, floors, wings, odcs)
 * into one flat table. Simpler for this app since we don't need to filter independently.
 */
@Entity
@Table(name = "locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String building;   // e.g. "Tower A"

    @Column(nullable = false)
    private String floor;      // e.g. "2" or "Ground"

    private String wing;       // e.g. "North" - optional

    private String odc;        // e.g. "ODC-101" - optional
}
