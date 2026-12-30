package com.sy.wb.controller;

import com.sy.wb.domain.BusSchedule;
import com.sy.wb.repository.BusScheduleRepository;
import com.sy.wb.service.ScheduleSyncService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ScheduleController {

  private final ScheduleSyncService scheduleSyncService;
  private final BusScheduleRepository busScheduleRepository;

  @GetMapping("/schedules")
  public String getSchedules(
      @RequestParam(required = false) String depId,
      @RequestParam(required = false) String arrId,
      @RequestParam(required = false) String date,
      Model model
  ) {
    List<BusSchedule> schedules = Collections.emptyList();

    // 파라미터 3개가 모두 들어왔을 때만 API 동기화 후 조회
    if (depId != null && !depId.isBlank()
        && arrId != null && !arrId.isBlank()
        && date != null && !date.isBlank()) {

      scheduleSyncService.syncIntercitySchedules(depId, arrId, date, 1, 20);
      schedules = busScheduleRepository.findAll();
    }

    // 화면(HTML)에서 꺼내 쓸 이름("schedules" 등)으로 Model 바구니에 담기
    model.addAttribute("schedules", schedules);
    model.addAttribute("depId", depId);
    model.addAttribute("arrId", arrId);
    model.addAttribute("date", date);

    return "schedules";
  }
}
