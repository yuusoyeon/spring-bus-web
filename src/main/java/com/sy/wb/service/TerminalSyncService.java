package com.sy.wb.service;

import com.sy.wb.domain.enums.BusType;
import com.sy.wb.domain.Terminal;
import com.sy.wb.dto.TagoTerminalResponse;
import com.sy.wb.external.tago.TagoApiClient;
import com.sy.wb.repository.TerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TerminalSyncService {

  private final TagoApiClient tagoApiClient;
  private final TerminalRepository terminalRepository;

  @Transactional
  public int syncIntercityTerminals(int pageNo, int numOfRows) {
    TagoTerminalResponse result = tagoApiClient.fetchIntercityTerminals(pageNo, numOfRows);

    if (result == null || result.response() == null
        || result.response().body() == null
        || result.response().body().items() == null
        || result.response().body().items().item() == null) {
      return 0;
    }

    List<Terminal> terminals = result.response().body().items().item().stream()
        .map(item -> Terminal.builder()
            .terminalId(item.terminalId())
            .terminalNm(item.terminalNm())
            .cityName(item.cityName())
            .busType(BusType.INTERCITY)
            .build())
        .toList();

    terminalRepository.saveAll(terminals);
    return terminals.size();
  }
}