package com.example.musicrecommend.controller;

import com.example.musicrecommend.config.RagflowConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ragflow")
public class RagflowController {
    private final WebClient webClient;
    private final RagflowConfig ragflowConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/completions")
    public Object sendMessage(@RequestBody Map<String, Object> requestBody) {

        String question = (String) requestBody.get("question");
        String sessionId = (String) requestBody.get("sessionId");
        Object streamObj = requestBody.get("stream");

        // 判断是否使用流式响应
        boolean stream = false;
        if (streamObj != null) {
            stream = (streamObj instanceof Boolean) ? (Boolean) streamObj :
                    (streamObj instanceof String) ? Boolean.parseBoolean((String) streamObj) : false;
        }

        if (question == null || question.trim().isEmpty()) {
            return createErrorResponse(102, "question is required");
        }

        // 清理 Agent ID
        String cleanAgentId = ragflowConfig.getRagflowAgentId().split("#")[0].trim();

        // 构建请求参数
        Map<String, Object> ragflowReq = new HashMap<>();
        ragflowReq.put("question", question.trim());
        ragflowReq.put("stream", stream);

        if (sessionId != null && !sessionId.trim().isEmpty()) {
            ragflowReq.put("session_id", sessionId.trim());
        }

        String url = ragflowConfig.getRagflowUrl() + "/api/v1/agents/" + cleanAgentId + "/completions";

        log.info("请求问题: {}", question);
        log.info("会话ID: {}", sessionId != null ? sessionId : "自动创建");
        log.info("流式模式: {}", stream);

        try {
            if (stream) {
                // 流式响应
                return handleStreamResponse(url, ragflowReq);
            } else {
                // 非流式响应
                return handleNonStreamResponse(url, ragflowReq);
            }

        } catch (WebClientResponseException e) {
            log.error("HTTP错误 - 状态码: {}, 响应: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return createErrorResponse(e.getStatusCode().value(), "HTTP错误: " + e.getStatusCode());
        } catch (Exception e) {
            log.error("请求异常: ", e);
            return createErrorResponse(500, "请求异常: " + e.getMessage());
        }
    }

    private SseEmitter handleStreamResponse(String url, Map<String, Object> ragflowReq) {
        SseEmitter emitter = new SseEmitter(300_000L);

        // 原子变量,跟踪 emitter 状态
        AtomicBoolean emitterCompleted = new AtomicBoolean(false);

        try {
            Flux<String> streamData = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header("Authorization", "Bearer " + ragflowConfig.getRagflowApiKey())
                    .body(BodyInserters.fromValue(ragflowReq))
                    .accept(MediaType.TEXT_EVENT_STREAM)
                    .retrieve()
                    .bodyToFlux(String.class);

            AtomicBoolean isFirstMessage = new AtomicBoolean(true);
            String[] currentSessionId = new String[1];
            AtomicReference<Map<String, Object>> currentReferences = new AtomicReference<>(new HashMap<>());

            streamData.subscribe(
                    chunk -> {
                        try {
                            // 检查 emitter 是否已完成
                            if (emitterCompleted.get()) {
                                log.debug("Emitter 已完成，跳过数据发送");
                                return;
                            }

                            log.debug("收到原始数据: {}", chunk);

                            // 解析 JSON
                            if (chunk.trim().isEmpty()) {
                                return;
                            }

                            if (chunk.equals("[DONE]")) {
                                // 流结束
                                log.info("收到流结束信号");
                                if (!emitterCompleted.get()) {
                                    emitter.send(SseEmitter.event()
                                            .name("end")
                                            .data("{\"event\": \"end\"}"));
                                    emitterCompleted.set(true);
                                    emitter.complete();
                                }
                                return;
                            }

                            try {
                                // 解析 JSON 数据
                                Map<String, Object> eventData = parseJsonSafe(chunk);
                                log.debug("解析后的数据: {}", eventData);

                                // 构建发送给前端的事件
                                Map<String, Object> responseEvent = new HashMap<>();

                                // 保存会话ID
                                if (eventData.get("session_id") != null) {
                                    currentSessionId[0] = (String) eventData.get("session_id");
                                    responseEvent.put("session_id", currentSessionId[0]);
                                }

                                // 设置事件类型和消息ID
                                responseEvent.put("event", eventData.get("event"));
                                responseEvent.put("message_id", eventData.get("message_id"));
                                responseEvent.put("created_at", eventData.get("created_at"));
                                responseEvent.put("task_id", eventData.get("task_id"));

                                // 处理数据内容
                                if (eventData.get("data") instanceof Map) {
                                    Map<String, Object> dataMap = (Map<String, Object>) eventData.get("data");

                                    if (dataMap.get("content") != null) {
                                        responseEvent.put("content", dataMap.get("content"));
                                    }

                                    // 如果是消息结束事件，包含引用信息
                                    if ("message_end".equals(eventData.get("event"))) {
                                        if (dataMap.get("reference") instanceof Map) {
                                            currentReferences.set((Map<String, Object>) dataMap.get("reference"));
                                            responseEvent.put("reference", currentReferences);
                                        }
                                    }
                                }

                                // 发送事件到前端
                                String eventJson = objectMapper.writeValueAsString(responseEvent);
                                if (!emitterCompleted.get()) {
                                    emitter.send(SseEmitter.event()
                                            .name("message")
                                            .data(eventJson));
                                    log.debug("发送事件: {}", eventJson);
                                }

                            } catch (Exception e) {
                                log.warn("解析流数据失败: {}, 错误: {}", chunk, e.getMessage());
                                // 如果解析失败，尝试发送原始数据用于调试
                                try {
                                    if (!emitterCompleted.get()) {
                                        Map<String, Object> errorEvent = new HashMap<>();
                                        errorEvent.put("event", "debug");
                                        errorEvent.put("raw_data", chunk);
                                        String errorJson = objectMapper.writeValueAsString(errorEvent);
                                        emitter.send(SseEmitter.event()
                                                .name("debug")
                                                .data(errorJson));
                                    }
                                } catch (IOException ex) {
                                    log.error("发送调试事件失败", ex);
                                }
                            }
                        } catch (IOException e) {
                            log.error("发送SSE事件失败", e);
                        }
                    },
                    error -> {
                        log.error("流式响应错误", error);
                        try {
                            if (!emitterCompleted.get()) {
                                Map<String, Object> errorEvent = new HashMap<>();
                                errorEvent.put("event", "error");
                                errorEvent.put("message", error.getMessage());
                                String errorJson = objectMapper.writeValueAsString(errorEvent);
                                emitter.send(SseEmitter.event()
                                        .name("error")
                                        .data(errorJson));
                                emitterCompleted.set(true);
                                emitter.completeWithError(error);
                            }
                        } catch (IOException ex) {
                            log.error("发送错误事件失败", ex);
                            if (!emitterCompleted.get()) {
                                emitterCompleted.set(true);
                                emitter.completeWithError(error);
                            }
                        }
                    },
                    () -> {
                        log.info("流式响应完成");
                        // 发送结束事件
                        try {
                            if (!emitterCompleted.get()) {
                                emitter.send(SseEmitter.event()
                                        .name("end")
                                        .data("{\"event\": \"end\"}"));
                                emitterCompleted.set(true);
                                emitter.complete();
                            }
                        } catch (IOException e) {
                            log.error("发送结束事件失败", e);
                            if (!emitterCompleted.get()) {
                                emitterCompleted.set(true);
                                emitter.complete();
                            }
                        }
                    }
            );

            // 设置超时和完成回调
            emitter.onTimeout(() -> {
                log.warn("SSE连接超时");
                try {
                    if (!emitterCompleted.get()) {
                        Map<String, Object> timeoutEvent = new HashMap<>();
                        timeoutEvent.put("event", "error");
                        timeoutEvent.put("message", "请求超时");
                        String timeoutJson = objectMapper.writeValueAsString(timeoutEvent);
                        emitter.send(SseEmitter.event()
                                .name("error")
                                .data(timeoutJson));
                        emitterCompleted.set(true);
                        emitter.complete();
                    }
                } catch (IOException e) {
                    log.error("发送超时事件失败", e);
                    if (!emitterCompleted.get()) {
                        emitterCompleted.set(true);
                        emitter.complete();
                    }
                }
            });

            emitter.onCompletion(() -> {
                log.info("SSE连接完成");
                emitterCompleted.set(true);
            });

            emitter.onError((error) -> {
                log.error("SSE连接错误", error);
                emitterCompleted.set(true);
            });

        } catch (Exception e) {
            log.error("创建流式响应失败", e);
            try {
                if (!emitterCompleted.get()) {
                    Map<String, Object> errorEvent = new HashMap<>();
                    errorEvent.put("event", "error");
                    errorEvent.put("message", "创建流式连接失败: " + e.getMessage());
                    String errorJson = objectMapper.writeValueAsString(errorEvent);
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(errorJson));
                    emitterCompleted.set(true);
                    emitter.complete();
                }
            } catch (IOException ex) {
                log.error("发送初始错误事件失败", ex);
                if (!emitterCompleted.get()) {
                    emitterCompleted.set(true);
                    emitter.complete();
                }
            }
        }

        return emitter;
    }

    private Map<String, Object> handleNonStreamResponse(String url, Map<String, Object> ragflowReq) {
        Map<String, Object> response = webClient.post()
                .uri(url)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + ragflowConfig.getRagflowApiKey())
                .body(BodyInserters.fromValue(ragflowReq))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return extractUsefulResponse(response);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJsonSafe(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            log.warn("JSON解析失败: {}, 错误: {}", json, e.getMessage());
            return new HashMap<>();
        }
    }

    private Map<String, Object> extractUsefulResponse(Map<String, Object> rawResponse) {
        if (rawResponse == null) {
            return createErrorResponse(500, "响应为空");
        }

        Map<String, Object> usefulResponse = new HashMap<>();
        usefulResponse.put("code", rawResponse.get("code"));

        if (rawResponse.get("data") instanceof Map) {
            Map<String, Object> data = (Map<String, Object>) rawResponse.get("data");
            usefulResponse.put("session_id", data.get("session_id"));
            usefulResponse.put("message_id", data.get("message_id"));

            if (data.get("data") instanceof Map) {
                Map<String, Object> innerData = (Map<String, Object>) data.get("data");
                String content = (String) innerData.get("content");
                usefulResponse.put("content", content);

                if (innerData.get("reference") instanceof Map) {
                    Map<String, Object> reference = (Map<String, Object>) innerData.get("reference");
                    if (!reference.isEmpty()) {
                        usefulResponse.put("reference", reference);
                    }
                }
            }
        }

        log.info("提取后的响应: {}", usefulResponse);
        return usefulResponse;
    }

    private Map<String, Object> createErrorResponse(int code, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", code);
        errorResponse.put("message", message);
        return errorResponse;
    }
}