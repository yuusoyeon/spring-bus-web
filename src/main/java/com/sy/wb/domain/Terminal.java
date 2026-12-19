package com.sy.wb.domain;

import com.sy.wb.domain.enums.BusType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import jakarta.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Terminal {

    @Id
    @Column(length = 30)
    private String terminalId;

    @Column(nullable = false, length = 100)
    private String terminalNm;

    @Column(nullable = false, length = 10)
    private String cityCode;

    @Column(nullable = false, length = 50)
    private String cityName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BusType busType;

}
