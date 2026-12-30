package com.sy.wb.config;

import com.sy.wb.domain.Terminal;
import com.sy.wb.domain.enums.BusType;
import com.sy.wb.repository.TerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitRunner implements ApplicationRunner {

  private final TerminalRepository terminalRepository;

  @Override
  public void run(ApplicationArguments args) {
    if (terminalRepository.count() == 0) {
      terminalRepository.save(Terminal.builder()
          .terminalId("NAI6193701") // 아까 테스트에 쓰신 실제 ID로 교체!
          .terminalNm("광주(유·스퀘어)")
          .cityName("광주광역시")
          .busType(BusType.INTERCITY)
          .build());

      terminalRepository.save(Terminal.builder()
          .terminalId("NAI5796001") // 아까 테스트에 쓰신 실제 ID로 교체!
          .terminalNm("순천")
          .cityName("전라남도")
          .busType(BusType.INTERCITY)
          .build());
    }
  }
}