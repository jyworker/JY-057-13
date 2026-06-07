package com.hugmom.back.controller;

import com.hugmom.back.common.Result;
import com.hugmom.back.entity.EmotionProfile;
import com.hugmom.back.entity.EmotionPushRecord;
import com.hugmom.back.entity.MemberHugReminder;
import com.hugmom.back.service.EmotionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/emotion")
public class EmotionController {

    @Autowired
    private EmotionService emotionService;

    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        log.info("获取用户情感画像, userId: {}", userId);

        Map<String, Object> profile = emotionService.getDesensitizedProfile(userId);
        return Result.success("获取成功", profile);
    }

    @PostMapping("/profile/refresh")
    public Result<Map<String, Object>> refreshProfile(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        log.info("刷新用户情感画像, userId: {}", userId);

        emotionService.buildOrUpdateProfile(userId);
        Map<String, Object> profile = emotionService.getDesensitizedProfile(userId);
        return Result.success("画像更新成功", profile);
    }

    @GetMapping("/push/list")
    public Result<List<EmotionPushRecord>> getPushRecords(
            HttpServletRequest request,
            @RequestParam(defaultValue = "20") Integer limit) {
        String userId = (String) request.getAttribute("userId");
        log.info("获取暖心文案推送列表, userId: {}, limit: {}", userId, limit);

        List<EmotionPushRecord> records = emotionService.getPushRecords(userId, limit);
        return Result.success("获取成功", records);
    }

    @PostMapping("/push/read")
    public Result<Boolean> markPushAsRead(@RequestBody Map<String, String> params) {
        String pushId = params.get("pushId");
        log.info("标记推送消息已读, pushId: {}", pushId);

        boolean success = emotionService.markPushAsRead(pushId);
        return Result.success(success ? "标记成功" : "标记失败", success);
    }

    @PostMapping("/push/send")
    public Result<EmotionPushRecord> sendWarmMessage(
            HttpServletRequest request,
            @RequestBody Map<String, String> params) {
        String userId = (String) request.getAttribute("userId");
        String pushType = params.getOrDefault("pushType", "encouragement");
        log.info("手动发送暖心文案, userId: {}, pushType: {}", userId, pushType);

        EmotionPushRecord record = emotionService.pushWarmMessage(userId, pushType);
        return Result.success("推送成功", record);
    }

    @GetMapping("/reminder/list")
    public Result<List<MemberHugReminder>> getReminders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "20") Integer limit) {
        String userId = (String) request.getAttribute("userId");
        log.info("获取拥抱提醒列表, userId: {}, limit: {}", userId, limit);

        List<MemberHugReminder> reminders = emotionService.getReminders(userId, limit);
        return Result.success("获取成功", reminders);
    }

    @PostMapping("/reminder/check")
    public Result<List<MemberHugReminder>> checkAndGenerateReminders(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        log.info("检查并生成拥抱提醒, userId: {}", userId);

        List<MemberHugReminder> reminders = emotionService.checkAndGenerateReminders(userId);
        return Result.success(reminders.isEmpty() ? "暂无新提醒" : "生成" + reminders.size() + "条提醒", reminders);
    }

    @PostMapping("/reminder/read")
    public Result<Boolean> markReminderAsRead(@RequestBody Map<String, String> params) {
        String reminderId = params.get("reminderId");
        log.info("标记提醒已读, reminderId: {}", reminderId);

        boolean success = emotionService.markReminderAsRead(reminderId);
        return Result.success(success ? "标记成功" : "标记失败", success);
    }

    @GetMapping("/memorial/predict")
    public Result<Map<String, Object>> predictMemorialNeed(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        log.info("预测纪念空间需求, userId: {}", userId);

        Map<String, Object> prediction = emotionService.predictMemorialNeed(userId);
        return Result.success("获取成功", prediction);
    }
}
