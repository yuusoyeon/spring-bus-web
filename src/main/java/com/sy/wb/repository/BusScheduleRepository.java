package com.sy.wb.repository;

import com.sy.wb.domain.BusSchedule;
import com.sy.wb.domain.Route;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusScheduleRepository extends JpaRepository<BusSchedule, Long> {

  boolean existsByRouteAndDepPlandTimeAndArrPlandTime(
      Route route, LocalDateTime depPlandTime, LocalDateTime arrPlandTime
  );

  List<BusSchedule> findByRouteDepTerminalTerminalIdAndRouteArrTerminalTerminalId(
      String depId, String arrId
  );

}
