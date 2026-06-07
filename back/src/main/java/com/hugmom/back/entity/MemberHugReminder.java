package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class MemberHugReminder implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String reminderId;

    private String userId;

    private String memberId;

    private String memberNickname;

    private Integer daysWithoutHug;

    private String reminderContent;

    private Boolean isSent;

    private Boolean isRead;

    private LocalDateTime sendTime;

    private LocalDateTime readTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
