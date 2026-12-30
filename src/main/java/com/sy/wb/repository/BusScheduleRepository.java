package com.sy.wb.repository;

import com.sy.wb.domain.BusSchedule;
import com.sy.wb.domain.Route;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusScheduleRepository extends JpaRepository<BusSchedule, Long> {
  // 중복 노선 체크 메서드 있어야 함.

  boolean existsByRouteAndDepPlandTimeAndArrPlandTime(
      Route route, LocalDateTime depPlandTime, LocalDateTime arrPlandTime
  );
}
