package com.sy.wb.service;


import com.sy.wb.domain.BusSchedule;
import com.sy.wb.domain.Route;
import com.sy.wb.domain.Terminal;
import com.sy.wb.domain.enums.BusType;
import com.sy.wb.dto.TagoScheduleResponse;
import com.sy.wb.dto.TagoScheduleResponse.Item;
import com.sy.wb.external.tago.TagoApiClient;
import com.sy.wb.repository.BusScheduleRepository;
import com.sy.wb.repository.RouteRepository;
import com.sy.wb.repository.TerminalRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScheduleSyncService {

  private final TagoApiClient tagoApiClient;
  private final TerminalRepository terminalRepository;
  private final RouteRepository routeRepository;
  private final BusScheduleRepository busScheduleRepository;

  private static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  @Transactional
  public int syncIntercitySchedules(
      String depTerminalId, String arrTerminalId, String depPlandTime, int pageNo, int numOfRows
  ) {

    // 1. 출발/도착 Terminal 엔티티 조회
    Terminal depTerminal = terminalRepository.findById(depTerminalId)
        .orElseThrow(() -> new IllegalArgumentException("출발 터미널이 없습니다: " + depTerminalId));
    Terminal arrTerminal = terminalRepository.findById(arrTerminalId)
        .orElseThrow(() -> new IllegalArgumentException("도착 터미널이 없습니다: " + arrTerminalId));

    // 2. TAGO API 호출 및 방어 체크
    TagoScheduleResponse result = tagoApiClient.fetchIntercitySchedules(
        depTerminalId, arrTerminalId, depPlandTime, pageNo, numOfRows
    );

    if (result == null || result.response() == null
        || result.response().body() == null
        || result.response().body().items() == null
        || result.response().body().items().item() == null) {
      return 0;
    }

    List<Item> items = result.response().body().items().item();
    int savedCount = 0;

    for (TagoScheduleResponse.Item item : items) {
      // 3. 숫자(Long) -> LocalDateTime 변환
      LocalDateTime depTime = LocalDateTime.parse(String.valueOf(item.depPlandTime()), DATE_TIME_FORMATTER);
      LocalDateTime arrTime = LocalDateTime.parse(String.valueOf(item.arrPlandTime()), DATE_TIME_FORMATTER);

      // 4. Route 조회 (없으면 새로 저장)
      Route route = routeRepository.findById(item.routeId())
          .orElseGet(() -> routeRepository.save(
              Route.builder()
                  .routeId(item.routeId())
                  .depTerminal(depTerminal)
                  .arrTerminal(arrTerminal)
                  .busType(BusType.INTERCITY)
                  .durationMinutes((int) Duration.between(depTime, arrTime).toMinutes())
                  .build()
          ));

      // 5. BusSchedule 중복 체크 후 저장
      boolean exists = busScheduleRepository.existsByRouteAndDepPlandTimeAndArrPlandTime(
          route, depTime, arrTime
      );

      if (!exists) {
        busScheduleRepository.save(
            BusSchedule.builder()
                .route(route)
                .serviceDate(depTime.toLocalDate())
                .depPlandTime(depTime)
                .arrPlandTime(arrTime)
                .gradeNm(item.gradeNm())
                .charge(item.charge())
                .build()
        );
        savedCount++;
      }
    }

    return savedCount;
  }
}
