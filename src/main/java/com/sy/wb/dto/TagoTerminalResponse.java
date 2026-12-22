package com.sy.wb.dto;

import java.util.List;

public record TagoTerminalResponse(Response response) {
  public record Response(Body body) {}
  public record Body(Items items, int totalCount) {}
  public record Items(List<Item> item) {}
  public record Item(
      String terminalId,
      String cityName,
      String terminalNm
  ) {}
}