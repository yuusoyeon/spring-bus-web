package com.sy.wb.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import com.sy.wb.domain.Terminal;
import com.sy.wb.repository.TerminalRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TerminalSyncServiceTest {

  @Autowired
  private TerminalSyncService terminalSyncService;

  @Autowired
  private TerminalRepository terminalRepository;

  @Test
  void 시외버스_터미널_10개_동기화_테스트() {
    //given & then
    int savedCount = terminalSyncService.syncIntercityTerminals(1, 10);

    //then
    List<Terminal> terminals = terminalRepository.findAll();
    System.out.println("savedCount = " + savedCount);
    terminals.forEach(t -> System.out.println(t.getTerminalId() + " | " + t.getCityName() + " | " + t.getTerminalNm()));

    assertThat(savedCount).isGreaterThan(0);
    assertThat(terminals.size()).isEqualTo(savedCount);
  }

}