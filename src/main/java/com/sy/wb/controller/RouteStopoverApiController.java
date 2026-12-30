package com.sy.wb.controller;

import com.sy.wb.domain.Route;
import com.sy.wb.domain.RouteStopover;
import com.sy.wb.domain.enums.SourceType;
import com.sy.wb.repository.RouteRepository;
import com.sy.wb.repository.RouteStopoverRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/routes/{routeId}/stopovers")
@RequiredArgsConstructor
public class RouteStopoverApiController {

  private final RouteRepository routeRepository;
  private final RouteStopoverRepository routeStopoverRepository;

  // 요청용 DTO
  public record StopoverRequest(
      String stopoverName,
      Integer stopOrder,
      Integer estimatedOffsetMin,
      Boolean isDropoffOnly,
      SourceType sourceType
  ) {}

  // 응답용 DTO
  public record StopoverResponse(
      Long id,
      String routeId,
      String stopoverName,
      Integer stopOrder,
      Integer estimatedOffsetMin,
      SourceType sourceType,
      Boolean isDropoffOnly
  ) {
    public static StopoverResponse from(RouteStopover s) {
      return new StopoverResponse(
          s.getId(),
          s.getRoute().getRouteId(),
          s.getStopoverName(),
          s.getStopOrder(),
          s.getEstimatedOffsetMin(),
          s.getSourceType(),
          s.getIsDropoffOnly()
      );
    }
  }

  // 1. 경유지 목록 조회 (JSON)
  @GetMapping
  public List<StopoverResponse> getStopovers(@PathVariable String routeId) {
    return routeStopoverRepository.findByRouteRouteIdOrderByStopOrderAsc(routeId)
        .stream()
        .map(StopoverResponse::from)
        .toList();
  }

  // 2. 경유지 등록 (JSON)
  @PostMapping
  public ResponseEntity<StopoverResponse> createStopover(
      @PathVariable String routeId,
      @RequestBody StopoverRequest req
  ) {
    Route route = routeRepository.findById(routeId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 노선입니다: " + routeId));

    // stopOrder 중복 방어
    if (routeStopoverRepository.existsByRouteRouteIdAndStopOrder(routeId, req.stopOrder())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 경유지 순서입니다: " + req.stopOrder());
    }

    RouteStopover saved = routeStopoverRepository.save(RouteStopover.builder()
        .route(route)
        .stopoverName(req.stopoverName())
        .stopOrder(req.stopOrder())
        .estimatedOffsetMin(req.estimatedOffsetMin())
        // 기본값 방어 로직
        .sourceType(req.sourceType() != null ? req.sourceType() : SourceType.USER_REPORT)
        .isDropoffOnly(req.isDropoffOnly() != null ? req.isDropoffOnly() : false)
        .build());

    return ResponseEntity.status(HttpStatus.CREATED).body(StopoverResponse.from(saved));
  }


}
