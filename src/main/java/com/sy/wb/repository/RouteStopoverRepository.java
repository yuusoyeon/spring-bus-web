package com.sy.wb.repository;

import com.sy.wb.domain.RouteStopover;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteStopoverRepository extends JpaRepository<RouteStopover, Long> {

  List<RouteStopover> findByRouteRouteIdOrderByStopOrderAsc(String routeId);

  boolean existsByRouteRouteIdAndStopOrder(String routeId, Integer stopOrder);

}
