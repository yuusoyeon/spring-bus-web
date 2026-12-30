package com.sy.wb.external.tago;

import com.sy.wb.dto.TagoScheduleResponse;
import com.sy.wb.dto.TagoTerminalResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.net.URI;

@Component
public class TagoApiClient {

  private final RestClient restClient;
  private final String serviceKey;

  public TagoApiClient(@Value("${tago.api.service-key}") String serviceKey) {
    this.serviceKey = serviceKey;
    this.restClient = RestClient.builder()
        .baseUrl("https://apis.data.go.kr/1613000/SuburbsBusInfo")
        .build();
  }

  public TagoTerminalResponse fetchIntercityTerminals(int pageNo, int numOfRows) {
    String url = String.format(
        "https://apis.data.go.kr/1613000/SuburbsBusInfo/GetSuberbsBusTrminlList?serviceKey=%s&pageNo=%d&numOfRows=%d&_type=json",
        serviceKey, pageNo, numOfRows
    );
    return restClient.get()
        .uri(URI.create(url))
        .retrieve()
        .body(TagoTerminalResponse.class);
  }

  public TagoScheduleResponse fetchIntercitySchedules(String depTerminalId, String arrTerminalId, String depPlandTime, int pageNo, int numOfRows){
    String url = String.format(
        "https://apis.data.go.kr/1613000/SuburbsBusInfo/GetStrtpntAlocFndSuberbsBusInfo?serviceKey=%s&depTerminalId=%s&arrTerminalId=%s&depPlandTime=%s&pageNo=%d&numOfRows=%d&_type=json",
        serviceKey, depTerminalId, arrTerminalId, depPlandTime, pageNo, numOfRows
    );
    return restClient.get()
        .uri(URI.create(url))
        .retrieve()
        .body(TagoScheduleResponse.class);
  }
}