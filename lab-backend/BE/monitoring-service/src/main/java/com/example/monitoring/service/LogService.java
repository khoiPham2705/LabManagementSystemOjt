package com.example.monitoring.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.example.monitoring.dto.LogEventResponse;
import com.example.monitoring.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogService {
    
    private final ElasticsearchClient elasticsearchClient;
     
    public PageResponse<LogEventResponse> searchLogs(
        String actorId, 
        String action, 
        String targetId, 
        int page, 
        int size
    ) {
        try {
            List<Query> mustQueries = new ArrayList<>();
            
            if (actorId != null && !actorId.isEmpty()) {
                mustQueries.add(Query.of(q -> q.match(m -> m.field("actorId").query(actorId))));
            }
            
            if (action != null && !action.isEmpty()) {
                mustQueries.add(Query.of(q -> q.match(m -> m.field("action").query(action))));
            }
            
            if (targetId != null && !targetId.isEmpty()) {
                mustQueries.add(Query.of(q -> q.match(m -> m.field("targetId").query(targetId))));
            }
            
            BoolQuery boolQuery = BoolQuery.of(b -> b.must(mustQueries));
            
            SearchRequest searchRequest = SearchRequest.of(s -> s
                .index("audit-logs-*")
                .query(q -> q.bool(boolQuery))
                .from(page * size)
                .size(size)
                .sort(sort -> sort.field(f -> f.field("@timestamp").order(co.elastic.clients.elasticsearch._types.SortOrder.Desc)))
            );
            
            SearchResponse<Map> response = elasticsearchClient.search(searchRequest, Map.class);
            
            List<LogEventResponse> logs = response.hits().hits().stream()
                .map(this::convertToLogEventResponse)
                .filter(log -> log != null)
                .collect(Collectors.toList());
            
            long totalElements = response.hits().total() != null ? response.hits().total().value() : 0;
            int totalPages = (int) Math.ceil((double) totalElements / size);
            
            return PageResponse.<LogEventResponse>builder()
                .content(logs)
                .currentPage(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
                
        } catch (Exception e) {
            log.error("Error searching logs from Elasticsearch", e);
            return PageResponse.<LogEventResponse>builder()
                .content(new ArrayList<>())
                .currentPage(page)
                .pageSize(size)
                .totalElements(0)
                .totalPages(0)
                .build();
        }
    }
    
    public LogEventResponse getLogById(String id) {
        try {
            var response = elasticsearchClient.get(g -> g
                .index("audit-logs-*")
                .id(id), 
                Map.class
            );
            
            if (response.found()) {
                return convertToLogEventResponse(response.source(), id);
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting log by id from Elasticsearch", e);
            return null;
        }
    }
    
    private LogEventResponse convertToLogEventResponse(Hit<Map> hit) {
        if (hit.source() == null) {
            return null;
        }
        return convertToLogEventResponse(hit.source(), hit.id());
    }
    
    private LogEventResponse convertToLogEventResponse(Map<String, Object> source, String id) {
        try {
            LocalDateTime timestamp = null;
            Object timestampObj = source.get("@timestamp");
            if (timestampObj != null) {
                try {
                    if (timestampObj instanceof String) {
                        String timestampStr = (String) timestampObj;
                        // Parse ISO 8601 format: 2025-11-10T16:06:26.198300447Z
                        timestamp = LocalDateTime.parse(timestampStr, 
                            java.time.format.DateTimeFormatter.ISO_DATE_TIME);
                    } else if (timestampObj instanceof Long) {
                        timestamp = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli((Long) timestampObj), 
                            ZoneId.systemDefault()
                        );
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse timestamp: {}", timestampObj, e);
                }
            }
            
            return LogEventResponse.builder()
                .id(id)
                .actorId(getStringValue(source, "actorId"))
                .actorName(getStringValue(source, "actorName"))
                .actorRole(getStringValue(source, "actorRole"))
                .action(getStringValue(source, "action"))
                .targetId(getStringValue(source, "targetId"))
                .targetType(getStringValue(source, "targetType"))
                .description(getStringValue(source, "description"))
                .ipAddress(getStringValue(source, "ipAddress"))
                .userAgent(getStringValue(source, "userAgent"))
                .service(getStringValue(source, "service"))
                .timestamp(timestamp)
                .build();
                
        } catch (Exception e) {
            log.error("Error converting source to LogEventResponse", e);
            return null;
        }
    }
    
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}