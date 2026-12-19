package com.sy.wb.domain;

import com.sy.wb.domain.enums.SourceType;
import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Id;


@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RouteStopover {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false, length = 100)
    private String stopoverName;

    @Column(nullable = false)
    private Integer stopOrder;

    private Integer estimatedOffsetMin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SourceType sourceType;

    @Column(nullable = false)
    private Boolean isDropoffOnly;
}
