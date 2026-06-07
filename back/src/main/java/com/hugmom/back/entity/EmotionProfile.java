package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class EmotionProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String profileId;

    private String userId;

    private Integer totalHugs;

    private Double avgHugDuration;

    private String emotionDistribution;

    private String timeDistribution;

    private String emotionTrend;

    private String currentMood;

    private Integer lowPeriodDays;

    private Boolean isLowPeriod;

    private Double memorialScore;

    private Boolean needMemorial;

    private LocalDateTime lastAnalyzeTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
