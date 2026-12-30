package com.sy.wb.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import com.sy.wb.domain.BusSchedule;
import com.sy.wb.domain.Route;
import com.sy.wb.domain.Terminal;
import com.sy.wb.domain.enums.BusType;
import com.sy.wb.external.tago.TagoApiClient;
import com.sy.wb.repository.BusScheduleRepository;
import com.sy.wb.repository.RouteRepository;
import com.sy.wb.repository.TerminalRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ScheduleSyncServiceTest {

  @Autowired
  private ScheduleSyncService scheduleSyncService;

  @Autowired
  private TerminalRepository terminalRepository;

  @Autowired
  private RouteRepository routeRepository;

  @Autowired
  private BusScheduleRepository busScheduleRepository;

  @Test
  void 시외버스_노선_및_시간표_동기화_중복방지_테스트() {
    // given: 포스트맨에서 확인했던 실제 광주(유·스퀘어), 순천 터미널 ID로 교체하세요!
    String depId = "NAI6193701";
    String arrId = "NAI5796001";

    terminalRepository.save(Terminal.builder()
        .terminalId(depId)
        .terminalNm("광주(유·스퀘어)")
        .cityName("광주광역시")
        .busType(BusType.INTERCITY)
        .build());

    terminalRepository.save(Terminal.builder()
        .terminalId(arrId)
        .terminalNm("순천")
        .cityName("전라남도")
        .busType(BusType.INTERCITY)
        .build());

    // when 1: 첫 번째 호출 (실제 TAGO API에서 10개 가져와서 저장)
    int firstSaved = scheduleSyncService.syncIntercitySchedules(depId, arrId, "20261230", 1, 10);

    // when 2: 똑같은 조건으로 두 번째 호출 (중복 체크 로직이 잘 막아주는지 확인!)
    int secondSaved = scheduleSyncService.syncIntercitySchedules(depId, arrId, "20261230", 1, 10);

    // then
    List<Route> routes = routeRepository.findAll();
    List<BusSchedule> schedules = busScheduleRepository.findAll();

    System.out.println("1차 저장된 시간표 수: " + firstSaved);
    System.out.println("2차 저장된 시간표 수(0이어야 성공): " + secondSaved);
    System.out.println("저장된 Route 수: " + routes.size());
    schedules.forEach(s -> System.out.println(
        s.getRoute().getRouteId() + " | "
            + s.getDepPlandTime() + " -> " + s.getArrPlandTime()
            + " | " + s.getGradeNm() + " | " + s.getCharge() + "원"
    ));

    assertThat(firstSaved).isGreaterThan(0);
    assertThat(secondSaved).isEqualTo(0);
  }
}