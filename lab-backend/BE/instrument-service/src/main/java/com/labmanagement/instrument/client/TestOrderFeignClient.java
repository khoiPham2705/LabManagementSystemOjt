// package com.labmanagement.instrument.client;

// import com.labmanagement.instrument.dto.RawResultRequest;
// import org.springframework.cloud.openfeign.FeignClient;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;

// import java.util.Map;

// @FeignClient(name = "test-order-service", path = "/test-results")
// public interface TestOrderFeignClient {

//     @PostMapping("/ingest")
//     Map<String, Object> ingestRawResult(@RequestBody RawResultRequest request);

// }
