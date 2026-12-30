package com.sy.wb.controller;

import com.sy.wb.domain.BusSchedule;
import com.sy.wb.repository.BusScheduleRepository;
import com.sy.wb.service.ScheduleSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleApiController {

  private final ScheduleSyncService scheduleSyncService;
  private final BusScheduleRepository busScheduleRepository;

  // 응답용 DTO (지연 로딩/순환 참조 방지)
  public record ScheduleResponse(
      Long id,
      String routeId,
      LocalDateTime depPlandTime,
      LocalDateTime arrPlandTime,
      String gradeNm,
      Integer charge
  ) {
    public static ScheduleResponse from(BusSchedule s) {
      return new ScheduleResponse(
          s.getId(),
          s.getRoute().getRouteId(),
          s.getDepPlandTime(),
          s.getArrPlandTime(),
          s.getGradeNm(),
          s.getCharge()
      );
    }
  }

  @GetMapping
  public List<ScheduleResponse> getSchedules(
      @RequestParam String depId,
      @RequestParam String arrId,
      @RequestParam String date
  ) {
    scheduleSyncService.syncIntercitySchedules(depId, arrId, date, 1, 20);

    return busScheduleRepository
        .findByRouteDepTerminalTerminalIdAndRouteArrTerminalTerminalId(depId, arrId)
        .stream()
        .map(ScheduleResponse::from)
        .toList();
  }
}