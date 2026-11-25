package com.hebei.tourism.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hebei.tourism.entity.TravelPlan;
import com.hebei.tourism.entity.TravelPlanItem;
import okhttp3.*;
import okio.BufferedSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.concurrent.TimeUnit;

@Service
public class AIService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * AI智能推荐
     */
    public String getRecommendation(String userPreference) {
        String systemPrompt = "你是河北省旅游智能助手，专注于河北省旅游景点、美食、住宿、文化等信息推荐。" +
                "请根据用户的偏好和需求，给出专业、详细、实用的旅游建议。回复要简洁明了，用中文回答。";
        return chat(systemPrompt, userPreference);
    }

    public void getRecommendationStream(String userPreference, Consumer<String> onChunk) {
        String systemPrompt = "你是河北省旅游智能助手，专注于河北省旅游景点、美食、住宿、文化等信息推荐。" +
                "请根据用户的偏好和需求，给出专业、详细、实用的旅游建议。回复要简洁明了，用中文回答。";
        streamChat(systemPrompt, userPreference, onChunk);
    }

    /**
     * AI生成旅游攻略
     */
    public String generateGuide(String destination, int days) {
        String systemPrompt = "你是河北省旅游攻略撰写专家，善于规划旅游行程和推荐景点美食。";
        String userMessage = "请为我生成一份" + destination + days + "日游攻略，包含：\n" +
                "1. 每天的行程安排（景点+用餐+住宿）\n" +
                "2. 各景点的游玩建议和注意事项\n" +
                "3. 当地特色美食推荐\n" +
                "4. 交通出行建议\n" +
                "5. 预算参考";
        return chat(systemPrompt, userMessage);
    }

    public void generateGuideStream(String destination, int days, Consumer<String> onChunk) {
        String systemPrompt = "你是河北省旅游攻略撰写专家，善于规划旅游行程和推荐景点美食。";
        String userMessage = "请为我生成一份" + destination + days + "日游攻略，包含：\n" +
                "1. 每天的行程安排（景点+用餐+住宿）\n" +
                "2. 各景点的游玩建议和注意事项\n" +
                "3. 当地特色美食推荐\n" +
                "4. 交通出行建议\n" +
                "5. 预算参考";
        streamChat(systemPrompt, userMessage, onChunk);
    }

    /**
     * AI智能客服
     */
    public String customerService(String question) {
        String systemPrompt = "你是河北省文旅平台的在线智能客服，负责回答用户关于平台使用、旅游咨询等问题。" +
                "回答要准确、礼貌、有帮助。如果问题超出你的知识范围，请建议用户联系人工客服。";
        return chat(systemPrompt, question);
    }

    /**
     * AI智能客服（流式）
     */
    public void customerServiceStream(String question, Consumer<String> onChunk) {
        String systemPrompt = "你是河北省文旅平台的在线智能客服，负责回答用户关于平台使用、旅游咨询等问题。" +
                "回答要准确、礼貌、有帮助。如果问题超出你的知识范围，请建议用户联系人工客服。";
        streamChat(systemPrompt, question, onChunk);
    }

    /**
     * 根据推荐结果自动结构化行程
     */
    public TravelPlan buildTravelPlanFromRecommendation(String preferences, int days, String budget, String recommendationText) {
        String systemPrompt = "你是河北旅游行程规划助手。请只输出JSON，不要输出任何解释文字。";
        String userPrompt = "请根据以下信息生成一个可保存的行程JSON。\n" +
                "用户偏好：" + safe(preferences) + "\n" +
                "出游天数：" + days + "\n" +
                "预算：" + safe(budget) + "\n" +
                "推荐内容：" + safe(recommendationText) + "\n\n" +
                "JSON格式必须严格如下：\n" +
                "{\n" +
                "  \"planName\": \"xx行程\",\n" +
                "  \"items\": [\n" +
                "    {\"targetName\":\"景点名称\",\"visitDate\":\"2026-03-01\",\"duration\":240}\n" +
                "  ]\n" +
                "}\n" +
                "要求：\n" +
                "1) items按游玩顺序排序；\n" +
                "2) visitDate必须是yyyy-MM-dd；\n" +
                "3) duration为分钟整数；\n" +
                "4) items至少3条。";

        String raw = chat(systemPrompt, userPrompt);
        String jsonText = extractJson(raw);
        JSONObject obj = JSON.parseObject(jsonText);

        TravelPlan plan = new TravelPlan();
        String planName = obj.getString("planName");
        plan.setName((planName == null || planName.trim().isEmpty()) ? "AI智能推荐行程" : planName.trim());
        plan.setStatus("SAVED");

        List<TravelPlanItem> items = new ArrayList<>();
        JSONArray arr = obj.getJSONArray("items");
        if (arr != null) {
            for (int i = 0; i < arr.size(); i++) {
                JSONObject itemObj = arr.getJSONObject(i);
                if (itemObj == null) continue;
                String targetName = itemObj.getString("targetName");
                if (targetName == null || targetName.trim().isEmpty()) continue;

                TravelPlanItem item = new TravelPlanItem();
                item.setTargetType("SCENIC");
                item.setTargetId(0L);
                item.setTargetName(targetName.trim());
                item.setDuration(itemObj.getInteger("duration") == null ? 240 : itemObj.getInteger("duration"));
                item.setSortOrder(i + 1);

                String visitDateStr = itemObj.getString("visitDate");
                try {
                    if (visitDateStr != null && !visitDateStr.trim().isEmpty()) {
                        item.setVisitDate(Date.valueOf(visitDateStr.trim()));
                    }
                } catch (Exception ignored) {
                }
                items.add(item);
            }
        }

        if (items.isEmpty()) {
            TravelPlanItem fallback = new TravelPlanItem();
            fallback.setTargetType("SCENIC");
            fallback.setTargetId(0L);
            fallback.setTargetName("河北热门景点");
            fallback.setDuration(240);
            fallback.setSortOrder(1);
            items.add(fallback);
        }
        plan.setItems(items);
        return plan;
    }

    private String chat(String systemPrompt, String userMessage) {
        try {
            JSONObject body = new JSONObject();
            body.put("model", model);

            JSONArray messages = new JSONArray();

            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);

            RequestBody requestBody = RequestBody.create(
                    body.toJSONString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(apiUrl + "/v1/chat/completions")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build();

            Response response = client.newCall(request).execute();
            if (response.isSuccessful() && response.body() != null) {
                String responseBody = response.body().string();
                JSONObject jsonResponse = JSON.parseObject(responseBody);
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    return choices.getJSONObject(0).getJSONObject("message").getString("content");
                }
            }
            return "AI服务暂时不可用，请稍后再试。";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI服务请求失败：" + e.getMessage();
        }
    }

    private void streamChat(String systemPrompt, String userMessage, Consumer<String> onChunk) {
        try {
            JSONObject body = new JSONObject();
            body.put("model", model);
            body.put("stream", true);

            JSONArray messages = new JSONArray();

            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);

            RequestBody requestBody = RequestBody.create(
                    body.toJSONString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(apiUrl + "/v1/chat/completions")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build();

            Response response = client.newCall(request).execute();
            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("AI服务暂时不可用，请稍后再试。");
            }

            BufferedSource source = response.body().source();
            while (!source.exhausted()) {
                String line = source.readUtf8Line();
                if (line == null) continue;
                line = line.trim();
                if (!line.startsWith("data:")) continue;

                String payload = line.substring(5).trim();
                if ("[DONE]".equals(payload)) break;

                JSONObject chunkJson = JSON.parseObject(payload);
                JSONArray choices = chunkJson.getJSONArray("choices");
                if (choices == null || choices.isEmpty()) continue;

                JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                if (delta == null) continue;

                String content = delta.getString("content");
                if (content != null && !content.isEmpty()) {
                    onChunk.accept(content);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("AI服务请求失败：" + e.getMessage(), e);
        }
    }

    private String extractJson(String raw) {
        if (raw == null) return "{}";
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return raw.substring(start, end + 1);
        }
        return "{}";
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }
}
