# 情感画像系统开发对话记录

**日期**: 2026-06-07
**项目**: 拥抱妈妈·爱在平安 - 后端服务

---

## 用户需求

基于用户历史拥抱频率、情感标签分布、使用时间段等数据构建情感画像。实现：
1. 低谷期智能推送暖心文案
2. 长期未拥抱的成员温馨提醒
3. 根据情感趋势预测用户可能需要纪念空间功能
4. 提供画像数据的脱敏 API 供前端可视化

---

## 实现内容

### 1. 新增实体类 (3个)

| 文件 | 说明 |
|------|------|
| [EmotionProfile.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/entity/EmotionProfile.java) | 用户情感画像实体 |
| [EmotionPushRecord.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/entity/EmotionPushRecord.java) | 暖心文案推送记录 |
| [MemberHugReminder.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/entity/MemberHugReminder.java) | 成员拥抱提醒 |

### 2. 数据库脚本

| 文件 | 说明 |
|------|------|
| [emotion_schema.sql](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/database/emotion_schema.sql) | 3张新表 + 测试数据 |

**新增数据表**:
- `hm_emotion_profile` - 用户情感画像表
- `hm_emotion_push_record` - 暖心文案推送记录表
- `hm_member_hug_reminder` - 成员拥抱提醒表

### 3. Mapper层 (3个新接口 + 1个扩展)

| 文件 | 说明 |
|------|------|
| [EmotionProfileMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/mapper/EmotionProfileMapper.java) | 情感画像Mapper |
| [EmotionPushRecordMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/mapper/EmotionPushRecordMapper.java) | 推送记录Mapper |
| [MemberHugReminderMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/mapper/MemberHugReminderMapper.java) | 拥抱提醒Mapper |
| [HugRecordMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/mapper/HugRecordMapper.java) | 扩展了5个查询方法 |

### 4. Service层

| 文件 | 说明 |
|------|------|
| [EmotionService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/service/EmotionService.java) | 情感服务接口 |
| [EmotionServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/service/impl/EmotionServiceImpl.java) | 核心实现 |

### 5. Controller层

| 文件 | 说明 |
|------|------|
| [EmotionController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-13/back/src/main/java/com/hugmom/back/controller/EmotionController.java) | 脱敏API接口 |

---

## 核心功能说明

### 情感画像构建
- 基于历史拥抱频率、情感标签分布、使用时间段
- 自动计算平均拥抱时长、情感标签占比、活跃时段分布
- 生成情感趋势曲线（按周统计）

### 低谷期智能检测与推送
- **检测算法**: 近2周拥抱量较前2周下降≥50%判定为低谷期
- **文案库**: 3类共15条暖心文案（低谷期、鼓励、思念安慰）
- 支持手动/自动推送，随机选取文案

### 长期未拥抱成员提醒
- **阈值**: 超过7天未拥抱自动触发提醒
- **智能去重**: 3天内不重复提醒同一成员
- 内置4种提醒模板，动态填充成员昵称和天数

### 纪念空间需求预测
- **评分维度**: 是否有已故成员(40分) + 距最后拥抱天数(0-20分) + 思念标签占比(0-30分)
- **阈值**: 评分≥70分推荐使用纪念空间功能

### 脱敏API设计
- 用户ID哈希化处理（`userIdHash`）
- 仅返回聚合统计数据，不暴露原始隐私信息

---

## API接口列表

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/emotion/profile` | 获取脱敏情感画像 |
| POST | `/api/emotion/profile/refresh` | 刷新并返回画像 |
| GET | `/api/emotion/push/list` | 获取暖心推送列表 |
| POST | `/api/emotion/push/read` | 标记推送已读 |
| POST | `/api/emotion/push/send` | 手动发送暖心文案 |
| GET | `/api/emotion/reminder/list` | 获取拥抱提醒列表 |
| POST | `/api/emotion/reminder/check` | 检查并生成新提醒 |
| POST | `/api/emotion/reminder/read` | 标记提醒已读 |
| GET | `/api/emotion/memorial/predict` | 预测纪念空间需求 |

---

## 验证结果

- ✅ Maven编译通过
- ✅ 无诊断错误
- ✅ 代码风格与现有项目一致
