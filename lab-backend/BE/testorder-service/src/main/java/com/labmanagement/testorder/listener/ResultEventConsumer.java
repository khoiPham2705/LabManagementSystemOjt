package com.labmanagement.testorder.listener;

import com.labmanagement.testorder.dto.RawResultInputDTO;
import com.labmanagement.testorder.service.TestResultService;
import com.labmanagement.testorder.util.GatewayUserUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResultEventConsumer {

    private final TestResultService testResultService;

   
    @KafkaListener(topics = "${kafka.topic.raw-result:RAW_RESULT_TOPIC}", groupId = "${kafka.group-id:test-order-group}")
    public void consumeRawResult(String rawHl7Message) {
        log.info("📥 [Kafka Consumer] Received RAW HL7 Message");
        log.debug("Payload: {}", rawHl7Message);

        try {
            RawResultInputDTO dto = new RawResultInputDTO();
            dto.setRawPayload(rawHl7Message);

            testResultService.saveRawResultToQueueAndProcess(dto, GatewayUserUtil.getCurrentUserId());

            log.info("✅ [Kafka Consumer] Successfully processed and queued HL7 message.");

        } catch (Exception e) {
            log.error("❌ [Kafka Consumer] Failed to process message: {}", e.getMessage());
            
        }
    }
}