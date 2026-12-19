package com.sy.wb.domain;

import com.sy.wb.domain.enums.BusType;
import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Route {

    @Id
    @Column(length = 40)
    private String routeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dep_terminal_id", nullable = false)
    private Terminal depTerminal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arr_terminal_id", nullable = false)
    private Terminal arrTerminal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BusType busType;

    private Integer durationMinutes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
