package com.sy.wb.controller;

import com.sy.wb.domain.Route;
import com.sy.wb.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class RouteController {

  private final RouteRepository routeRepository;

  @GetMapping("/routes/{routeId}/stopovers")
  public String stopoversPage(@PathVariable String routeId, Model model) {
    Route route = routeRepository.findById(routeId)
        .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 노선입니다: " + routeId));

    model.addAttribute("route", route);
    return "route-stopovers";
  }
}