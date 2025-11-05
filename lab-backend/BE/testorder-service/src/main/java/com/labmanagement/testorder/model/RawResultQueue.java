package com.labmanagement.testorder.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@Document(collection = "raw_result_queue")
public class RawResultQueue {
    
    @Id
    private String id;

    @Indexed
    private String orderCode;
    
    private String rawPayload;

    private String status = "PENDING";

    @CreatedDate
    private Date receivedAt = new Date();

    private Date processedAttemptAt;

    private String errorMessage;

    
}
