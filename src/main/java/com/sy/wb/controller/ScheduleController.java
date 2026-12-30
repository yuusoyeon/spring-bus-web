package com.sy.wb.controller;

import com.sy.wb.repository.TerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ScheduleController {

  private final TerminalRepository terminalRepository;

  @GetMapping("/schedules")
  public String schedulesPage(Model model) {
    model.addAttribute("terminals", terminalRepository.findAll());
    return "schedules";
  }
}