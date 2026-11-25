package com.hebei.tourism.controller;

import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.TravelPlan;
import com.hebei.tourism.service.AIService;
import com.hebei.tourism.service.TravelPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIService aiService;
    @Autowired
    private TravelPlanService travelPlanService;

    @PostMapping("/recommend")
    public Result<String> recommend(@RequestBody Map<String, String> params) {
        String combined = "偏好:" + params.getOrDefault("preferences", "") + "; 天数:" + params.getOrDefault("days", "") + "; 预算:" + params.getOrDefault("budget", "");
        return Result.success(aiService.getRecommendation(combined));
    }

    @PostMapping(value = "/recommend/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter recommendStream(@RequestBody Map<String, String> params) {
        final SseEmitter emitter = new SseEmitter(120000L);
        final String combined = "偏好:" + params.getOrDefault("preferences", "") + "; 天数:" + params.getOrDefault("days", "") + "; 预算:" + params.getOrDefault("budget", "");

        new Thread(() -> {
            try {
                aiService.getRecommendationStream(combined, chunk -> {
                    try {
                        emitter.send(SseEmitter.event().name("chunk").data(chunk));
                    } catch (Exception sendEx) {
                        throw new RuntimeException(sendEx);
                    }
                });
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("抱歉，推荐生成失败，请稍后再试。"));
                } catch (Exception ignored) {
                }
            } finally {
                emitter.complete();
            }
        }).start();

        return emitter;
    }

    @PostMapping("/guide")
    public Result<String> guide(@RequestBody Map<String, String> params) {
        String destination = params.getOrDefault("scenicName", "") + " " + params.getOrDefault("city", "");
        int days = 1;
        try { days = Integer.parseInt(params.getOrDefault("days", "1")); } catch (Exception e) {}
        return Result.success(aiService.generateGuide(destination, days));
    }

    @PostMapping(value = "/guide/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter guideStream(@RequestBody Map<String, String> params) {
        final SseEmitter emitter = new SseEmitter(120000L);
        final String destination = params.getOrDefault("scenicName", "") + " " + params.getOrDefault("city", "");
        int dayVal = 1;
        try { dayVal = Integer.parseInt(params.getOrDefault("days", "1")); } catch (Exception ignored) {}
        final int days = dayVal;

        new Thread(() -> {
            try {
                aiService.generateGuideStream(destination, days, chunk -> {
                    try {
                        emitter.send(SseEmitter.event().name("chunk").data(chunk));
                    } catch (Exception sendEx) {
                        throw new RuntimeException(sendEx);
                    }
                });
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("抱歉，讲解生成失败，请稍后再试。"));
                } catch (Exception ignored) {
                }
            } finally {
                emitter.complete();
            }
        }).start();

        return emitter;
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> params) {
        return Result.success(aiService.customerService(params.get("question")));
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody Map<String, String> params) {
        final SseEmitter emitter = new SseEmitter(120000L);
        final String question = params.getOrDefault("question", "");

        new Thread(() -> {
            try {
                aiService.customerServiceStream(question, chunk -> {
                    try {
                        emitter.send(SseEmitter.event().name("chunk").data(chunk));
                    } catch (Exception sendEx) {
                        throw new RuntimeException(sendEx);
                    }
                });
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("抱歉，回答出现异常，请稍后再试。"));
                } catch (Exception ignored) {
                }
            } finally {
                emitter.complete();
            }
        }).start();

        return emitter;
    }

    @PostMapping("/recommend/autoPlan")
    public Result<TravelPlan> autoCreatePlan(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String preferences = params.getOrDefault("preferences", "");
        String budget = params.getOrDefault("budget", "");
        String recommendation = params.getOrDefault("recommendation", "");
        int days = 3;
        try { days = Integer.parseInt(params.getOrDefault("days", "3")); } catch (Exception ignored) {}

        TravelPlan plan = aiService.buildTravelPlanFromRecommendation(preferences, days, budget, recommendation);
        plan.setUserId(userId);
        return travelPlanService.save(plan);
    }
}
