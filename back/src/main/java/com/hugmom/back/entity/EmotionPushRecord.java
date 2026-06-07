package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class EmotionPushRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String pushId;

    private String userId;

    private String pushType;

    private String content;

    private String emotionTag;

    private Boolean isRead;

    private LocalDateTime readTime;

    private LocalDateTime pushTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
