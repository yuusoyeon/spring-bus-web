package com.sy.wb.domain;

import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "bus_schedule",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_schedule_route_time",
                        columnNames = {"route_id", "dep_pland_time", "arr_pland_time"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class BusSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false)
    private LocalDate serviceDate;

    @Column(name = "dep_pland_time", nullable = false)
    private LocalDateTime depPlandTime;

    @Column(name = "arr_pland_time", nullable = false)
    private LocalDateTime arrPlandTime;

    @Column(length = 30)
    private String gradeNm;

    private Integer charge;
}
