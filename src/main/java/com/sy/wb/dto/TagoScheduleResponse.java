package com.sy.wb.dto;

import java.util.List;

public record TagoScheduleResponse(Response response) {
  public record Response(Body body) {}
  public record Body(Items items, int totalCount) {}
  public record Items(List<Item> item) {}
  public record Item(
      String routeId,
      String depPlaceNm,
      String arrPlaceNm,
      Long depPlandTime,
      Long arrPlandTime,
      int charge,
      String gradeNm
  ) {}

}

