package com.mango.milestone.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mango.milestone.model.Milestone;
import com.mango.milestone.model.Task;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class AiScheduleService {
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AiScheduleService() {
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
        this.objectMapper = new ObjectMapper();
    }

    public List<Milestone> extractMilestonesFromDocument(String documentText, String apiKey) throws IOException, InterruptedException {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API Key가 필요합니다.");
        }

        String prompt = "다음 문서는 프로젝트 계획서/RFP의 내용입니다.\n"
                + "이 문서의 핵심 마일스톤, 목표 일정(YYYY-MM-DD 형식), 세부 실행 태스크(tasks)를 분석하여 "
                + "반드시 아래 형식의 JSON 배열만 출력하세요:\n"
                + "[\n"
                + "  {\n"
                + "    \"title\": \"마일스톤 명칭\",\n"
                + "    \"description\": \"목표 및 기대 산출물\",\n"
                + "    \"category\": \"기획/개발/출시 등\",\n"
                + "    \"startDate\": \"2026-10-15\",\n"
                + "    \"targetDate\": \"2026-11-01\",\n"
                + "    \"tasks\": [\"세부 할 일 1\", \"세부 할 일 2\"]\n"
                + "  }\n"
                + "]\n\n"
                + "=== 문서 내용 ===\n"
                + (documentText.length() > 8000 ? documentText.substring(0, 8000) : documentText);

        GeminiPayload payload = new GeminiPayload(prompt);
        String requestBody = objectMapper.writeValueAsString(payload);
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey.trim();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(60))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("AI API 호출 실패: " + response.body());
        }

        JsonNode rootNode = objectMapper.readTree(response.body());
        String rawText = rootNode.at("/candidates/0/content/parts/0/text").asText();
        rawText = rawText.replaceAll("```json", "").replaceAll("```", "").trim();

        List<RawMilestoneDto> dtoList = objectMapper.readValue(rawText, new TypeReference<List<RawMilestoneDto>>() {});
        List<Milestone> result = new ArrayList<>();
        int mIdx = 1;
        for (RawMilestoneDto dto : dtoList) {
            Milestone m = new Milestone("m-" + (mIdx++), dto.title, dto.description, dto.category, dto.startDate, dto.targetDate);
            if (dto.tasks != null) {
                int tIdx = 1;
                for (String tTitle : dto.tasks) {
                    m.getTasks().add(new Task("t-" + m.getId() + "-" + (tIdx++), tTitle, false));
                }
            }
            result.add(m);
        }
        return result;
    }

    private static class GeminiPayload {
        public List<Content> contents = new ArrayList<>();
        public GeminiPayload(String prompt) {
            Content c = new Content();
            c.parts.add(new Part(prompt));
            contents.add(c);
        }
    }
    private static class Content { public List<Part> parts = new ArrayList<>(); }
    private static class Part { public String text; public Part(String t) { this.text = t; } }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class RawMilestoneDto {
        public String title;
        public String description;
        public String category;
        public String startDate;
        public String targetDate;
        public List<String> tasks;
    }
}
