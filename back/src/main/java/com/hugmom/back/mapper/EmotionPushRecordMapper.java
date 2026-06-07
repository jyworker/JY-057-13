package com.hugmom.back.mapper;

import com.hugmom.back.entity.EmotionPushRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EmotionPushRecordMapper {

    int insert(EmotionPushRecord record);

    int update(EmotionPushRecord record);

    EmotionPushRecord selectByPushId(@Param("pushId") String pushId);

    List<EmotionPushRecord> selectByUserId(@Param("userId") String userId, @Param("limit") Integer limit);

    int markAsRead(@Param("pushId") String pushId);
}
