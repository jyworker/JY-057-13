package com.hugmom.back.service.impl;

import com.alibaba.fastjson2.JSON;
import com.hugmom.back.entity.*;
import com.hugmom.back.mapper.*;
import com.hugmom.back.service.EmotionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class EmotionServiceImpl implements EmotionService {

    @Autowired
    private HugRecordMapper hugRecordMapper;

    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    @Autowired
    private EmotionProfileMapper emotionProfileMapper;

    @Autowired
    private EmotionPushRecordMapper emotionPushRecordMapper;

    @Autowired
    private MemberHugReminderMapper memberHugReminderMapper;

    private static final List<String> WARM_MESSAGES_LOW_PERIOD = Arrays.asList(
            "生活总有起伏，但爱你的人一直在。给妈妈一个拥抱，温暖彼此。",
            "每一个低谷都是向上的起点。远方的妈妈，正等着你的思念。",
            "难过的时候，记得有人在牵挂你。抱抱妈妈，也抱抱自己。",
            "风雨之后必有彩虹。今天，让拥抱成为你力量的源泉。",
            "不必逞强，想念就去拥抱。妈妈的爱，一直都在。"
    );

    private static final List<String> WARM_MESSAGES_ENCOURAGEMENT = Arrays.asList(
            "新的一天，从一个温暖的拥抱开始。妈妈在等你！",
            "每一天都值得被温柔以待。给妈妈一个拥抱吧。",
            "小小的拥抱，大大的力量。今天你拥抱妈妈了吗？",
            "让爱不等待，现在就给妈妈一个云端拥抱。",
            "忙碌的日子里，别忘了给最爱的人一个拥抱。"
    );

    private static final List<String> WARM_MESSAGES_COMFORT = Arrays.asList(
            "思念是一种温柔的痛。在纪念空间里，让爱永存。",
            "那些美好的回忆，从未离开。去纪念空间看看吧。",
            "爱不会消失，只是换了一种方式陪伴。纪念空间等你。",
            "想说的话，想分享的事，都可以在纪念空间倾诉。",
            "即使不在身边，爱也从未走远。纪念空间，留住温暖。"
    );

    private static final List<String> REMINDER_TEMPLATES = Arrays.asList(
            "你已经{days}天没给{nickname}拥抱了，ta一定很想你。",
            "距离上次拥抱{nickname}已经过去{days}天了，送去一个思念吧。",
            "{nickname}在等你的拥抱哦，已经{days}天没有收到了。",
            "时光飞逝，{days}天没拥抱{nickname}了，今天补一个吧。"
    );

    private static final int LOW_PERIOD_THRESHOLD_WEEKS = 2;
    private static final int LOW_PERIOD_DECLINE_RATIO = 50;
    private static final int REMINDER_DAYS_THRESHOLD = 7;
    private static final int MEMORIAL_SCORE_THRESHOLD = 70;

    @Override
    public EmotionProfile buildOrUpdateProfile(String userId) {
        log.info("开始构建/更新用户情感画像, userId: {}", userId);

        List<HugRecord> allHugs = hugRecordMapper.selectByUserId(userId);
        int totalHugs = allHugs.size();

        EmotionProfile profile = emotionProfileMapper.selectByUserId(userId);
        boolean isNew = (profile == null);

        if (isNew) {
            profile = new EmotionProfile();
            profile.setProfileId("profile_" + System.currentTimeMillis() + "_" + userId);
            profile.setUserId(userId);
        }

        profile.setTotalHugs(totalHugs);

        if (totalHugs > 0) {
            double avgDuration = allHugs.stream()
                    .mapToInt(HugRecord::getDuration)
                    .average()
                    .orElse(0.0);
            profile.setAvgHugDuration(avgDuration);

            Map<String, Integer> emotionDist = calculateEmotionDistribution(userId);
            profile.setEmotionDistribution(JSON.toJSONString(emotionDist));

            Map<String, Integer> timeDist = calculateTimeDistribution(userId);
            profile.setTimeDistribution(JSON.toJSONString(timeDist));

            List<Map<String, Object>> trend = calculateEmotionTrend(userId);
            profile.setEmotionTrend(JSON.toJSONString(trend));

            String currentMood = determineCurrentMood(emotionDist);
            profile.setCurrentMood(currentMood);

            boolean isLowPeriod = detectLowPeriod(userId);
            profile.setIsLowPeriod(isLowPeriod);
            profile.setLowPeriodDays(isLowPeriod ? calculateLowPeriodDays(userId) : 0);
        } else {
            profile.setAvgHugDuration(0.0);
            profile.setEmotionDistribution(JSON.toJSONString(new HashMap<>()));
            profile.setTimeDistribution(JSON.toJSONString(new HashMap<>()));
            profile.setEmotionTrend(JSON.toJSONString(new ArrayList<>()));
            profile.setCurrentMood("待激活");
            profile.setIsLowPeriod(false);
            profile.setLowPeriodDays(0);
        }

        Map<String, Object> memorialPrediction = calculateMemorialScore(userId);
        profile.setMemorialScore((Double) memorialPrediction.get("score"));
        profile.setNeedMemorial((Boolean) memorialPrediction.get("needMemorial"));

        profile.setLastAnalyzeTime(LocalDateTime.now());

        if (isNew) {
            emotionProfileMapper.insert(profile);
            log.info("创建新的情感画像, profileId: {}", profile.getProfileId());
        } else {
            emotionProfileMapper.update(profile);
            log.info("更新情感画像, profileId: {}", profile.getProfileId());
        }

        return profile;
    }

    @Override
    public EmotionProfile getProfile(String userId) {
        EmotionProfile profile = emotionProfileMapper.selectByUserId(userId);
        if (profile == null) {
            return buildOrUpdateProfile(userId);
        }
        return profile;
    }

    @Override
    public Map<String, Object> getDesensitizedProfile(String userId) {
        EmotionProfile profile = getProfile(userId);
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalHugs", profile.getTotalHugs());
        result.put("avgHugDuration", profile.getAvgHugDuration());
        result.put("emotionDistribution", JSON.parse(profile.getEmotionDistribution()));
        result.put("timeDistribution", JSON.parse(profile.getTimeDistribution()));
        result.put("emotionTrend", JSON.parse(profile.getEmotionTrend()));
        result.put("currentMood", profile.getCurrentMood());
        result.put("isLowPeriod", profile.getIsLowPeriod());
        result.put("lowPeriodDays", profile.getLowPeriodDays());
        result.put("memorialScore", profile.getMemorialScore());
        result.put("needMemorial", profile.getNeedMemorial());
        result.put("lastAnalyzeTime", profile.getLastAnalyzeTime());

        result.put("userIdHash", hashUserId(userId));

        return result;
    }

    @Override
    public EmotionPushRecord pushWarmMessage(String userId, String pushType) {
        log.info("推送暖心文案, userId: {}, pushType: {}", userId, pushType);

        List<String> messagePool;
        String emotionTag;

        switch (pushType) {
            case "low_period":
                messagePool = WARM_MESSAGES_LOW_PERIOD;
                emotionTag = "安慰";
                break;
            case "comfort":
                messagePool = WARM_MESSAGES_COMFORT;
                emotionTag = "思念";
                break;
            case "encouragement":
            default:
                messagePool = WARM_MESSAGES_ENCOURAGEMENT;
                emotionTag = "鼓励";
                break;
        }

        String content = messagePool.get(ThreadLocalRandom.current().nextInt(messagePool.size()));

        EmotionPushRecord record = new EmotionPushRecord();
        record.setPushId("push_" + System.currentTimeMillis() + "_" + userId);
        record.setUserId(userId);
        record.setPushType(pushType);
        record.setContent(content);
        record.setEmotionTag(emotionTag);
        record.setIsRead(false);
        record.setPushTime(LocalDateTime.now());

        emotionPushRecordMapper.insert(record);
        log.info("暖心文案推送成功, pushId: {}", record.getPushId());

        return record;
    }

    @Override
    public List<EmotionPushRecord> getPushRecords(String userId, Integer limit) {
        return emotionPushRecordMapper.selectByUserId(userId, limit != null ? limit : 20);
    }

    @Override
    public boolean markPushAsRead(String pushId) {
        return emotionPushRecordMapper.markAsRead(pushId) > 0;
    }

    @Override
    public List<MemberHugReminder> checkAndGenerateReminders(String userId) {
        log.info("检查并生成成员拥抱提醒, userId: {}", userId);
        List<MemberHugReminder> reminders = new ArrayList<>();

        List<FamilyMember> members = familyMemberMapper.selectByUserId(userId);

        for (FamilyMember member : members) {
            if (!"alive".equals(member.getStatus())) {
                continue;
            }

            LocalDateTime lastHugTime = member.getLastHugTime();
            if (lastHugTime == null) {
                lastHugTime = member.getCreateTime();
            }

            long daysSince = Duration.between(lastHugTime, LocalDateTime.now()).toDays();

            if (daysSince >= REMINDER_DAYS_THRESHOLD) {
                MemberHugReminder existing = memberHugReminderMapper.selectLatestByUserAndMember(userId, member.getMemberId());
                if (existing != null && existing.getCreateTime().plusDays(3).isAfter(LocalDateTime.now())) {
                    continue;
                }

                String template = REMINDER_TEMPLATES.get(ThreadLocalRandom.current().nextInt(REMINDER_TEMPLATES.size()));
                String content = template
                        .replace("{days}", String.valueOf(daysSince))
                        .replace("{nickname}", member.getNickname() != null ? member.getNickname() : member.getName());

                MemberHugReminder reminder = new MemberHugReminder();
                reminder.setReminderId("reminder_" + System.currentTimeMillis() + "_" + member.getMemberId());
                reminder.setUserId(userId);
                reminder.setMemberId(member.getMemberId());
                reminder.setMemberNickname(member.getNickname() != null ? member.getNickname() : member.getName());
                reminder.setDaysWithoutHug((int) daysSince);
                reminder.setReminderContent(content);
                reminder.setIsSent(true);
                reminder.setIsRead(false);
                reminder.setSendTime(LocalDateTime.now());

                memberHugReminderMapper.insert(reminder);
                reminders.add(reminder);
                log.info("生成拥抱提醒, reminderId: {}, memberId: {}", reminder.getReminderId(), member.getMemberId());
            }
        }

        return reminders;
    }

    @Override
    public List<MemberHugReminder> getReminders(String userId, Integer limit) {
        return memberHugReminderMapper.selectByUserId(userId, limit != null ? limit : 20);
    }

    @Override
    public boolean markReminderAsRead(String reminderId) {
        return memberHugReminderMapper.markAsRead(reminderId) > 0;
    }

    @Override
    public Map<String, Object> predictMemorialNeed(String userId) {
        return calculateMemorialScore(userId);
    }

    private Map<String, Integer> calculateEmotionDistribution(String userId) {
        List<Map<String, Object>> raw = hugRecordMapper.selectEmotionDistribution(userId);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map<String, Object> item : raw) {
            String emotion = (String) item.get("emotion");
            Long count = ((Number) item.get("count")).longValue();
            result.put(emotion, count.intValue());
        }
        return result;
    }

    private Map<String, Integer> calculateTimeDistribution(String userId) {
        List<Map<String, Object>> raw = hugRecordMapper.selectTimeDistribution(userId);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map<String, Object> item : raw) {
            String period = (String) item.get("timePeriod");
            Long count = ((Number) item.get("count")).longValue();
            result.put(period, count.intValue());
        }
        return result;
    }

    private List<Map<String, Object>> calculateEmotionTrend(String userId) {
        List<Map<String, Object>> raw = hugRecordMapper.selectWeeklyHugCount(userId, 8);
        List<Map<String, Object>> result = new ArrayList<>();

        for (int i = raw.size() - 1; i >= 0; i--) {
            Map<String, Object> item = raw.get(i);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("week", item.get("week"));
            point.put("count", ((Number) item.get("count")).intValue());
            result.add(point);
        }

        return result;
    }

    private String determineCurrentMood(Map<String, Integer> emotionDist) {
        if (emotionDist.isEmpty()) {
            return "未知";
        }
        return emotionDist.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("平静");
    }

    private boolean detectLowPeriod(String userId) {
        List<Map<String, Object>> weeklyCounts = hugRecordMapper.selectWeeklyHugCount(userId, LOW_PERIOD_THRESHOLD_WEEKS + 2);

        if (weeklyCounts.size() < 2) {
            return false;
        }

        int recentWeeksCount = 0;
        int previousWeeksCount = 0;

        for (int i = 0; i < Math.min(LOW_PERIOD_THRESHOLD_WEEKS, weeklyCounts.size()); i++) {
            recentWeeksCount += ((Number) weeklyCounts.get(i).get("count")).intValue();
        }

        int previousStart = Math.min(LOW_PERIOD_THRESHOLD_WEEKS, weeklyCounts.size());
        int previousEnd = Math.min(previousStart + LOW_PERIOD_THRESHOLD_WEEKS, weeklyCounts.size());
        for (int i = previousStart; i < previousEnd; i++) {
            previousWeeksCount += ((Number) weeklyCounts.get(i).get("count")).intValue();
        }

        if (previousWeeksCount == 0) {
            return recentWeeksCount == 0;
        }

        double declineRatio = (previousWeeksCount - recentWeeksCount) * 100.0 / previousWeeksCount;
        return declineRatio >= LOW_PERIOD_DECLINE_RATIO;
    }

    private int calculateLowPeriodDays(String userId) {
        List<HugRecord> hugs = hugRecordMapper.selectByUserId(userId);
        if (hugs.isEmpty()) {
            return 30;
        }

        LocalDateTime lastHug = hugs.get(0).getTimestamp();
        long days = Duration.between(lastHug, LocalDateTime.now()).toDays();
        return (int) Math.max(days, 1);
    }

    private Map<String, Object> calculateMemorialScore(String userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        double score = 0.0;

        List<FamilyMember> members = familyMemberMapper.selectByUserId(userId);
        boolean hasDeceasedMember = members.stream().anyMatch(m -> "deceased".equals(m.getStatus()));

        if (hasDeceasedMember) {
            score += 40;

            for (FamilyMember member : members) {
                if ("deceased".equals(member.getStatus())) {
                    LocalDateTime lastHug = member.getLastHugTime();
                    if (lastHug != null) {
                        long days = Duration.between(lastHug, LocalDateTime.now()).toDays();
                        if (days > 30) {
                            score += 20;
                        } else if (days > 7) {
                            score += 10;
                        }
                    }
                }
            }
        }

        List<HugRecord> hugs = hugRecordMapper.selectByUserId(userId);
        Map<String, Integer> emotionDist = calculateEmotionDistribution(userId);
        int missingCount = emotionDist.getOrDefault("思念", 0);
        int total = hugs.size();

        if (total > 0) {
            double missingRatio = missingCount * 100.0 / total;
            score += Math.min(missingRatio, 30);
        }

        score = Math.min(score, 100);
        boolean needMemorial = score >= MEMORIAL_SCORE_THRESHOLD;

        result.put("score", score);
        result.put("needMemorial", needMemorial);
        result.put("hasDeceasedMember", hasDeceasedMember);

        return result;
    }

    private String hashUserId(String userId) {
        if (userId == null) return null;
        int hash = Math.abs(userId.hashCode());
        return "user_" + String.format("%08X", hash);
    }
}
