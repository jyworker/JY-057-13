package com.hugmom.back.service;

import com.hugmom.back.entity.EmotionProfile;
import com.hugmom.back.entity.EmotionPushRecord;
import com.hugmom.back.entity.MemberHugReminder;

import java.util.List;
import java.util.Map;

public interface EmotionService {

    EmotionProfile buildOrUpdateProfile(String userId);

    EmotionProfile getProfile(String userId);

    Map<String, Object> getDesensitizedProfile(String userId);

    EmotionPushRecord pushWarmMessage(String userId, String pushType);

    List<EmotionPushRecord> getPushRecords(String userId, Integer limit);

    boolean markPushAsRead(String pushId);

    List<MemberHugReminder> checkAndGenerateReminders(String userId);

    List<MemberHugReminder> getReminders(String userId, Integer limit);

    boolean markReminderAsRead(String reminderId);

    Map<String, Object> predictMemorialNeed(String userId);
}
