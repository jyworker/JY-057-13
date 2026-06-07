package com.hugmom.back.mapper;

import com.hugmom.back.entity.HugRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 拥抱记录Mapper接口
 * 
 * @author HugMom Team
 */
@Mapper
public interface HugRecordMapper {

    /**
     * 插入拥抱记录
     */
    int insert(HugRecord record);

    /**
     * 根据成员ID查询拥抱历史
     */
    List<HugRecord> selectByMemberId(@Param("memberId") String memberId);

    /**
     * 获取拥抱统计数据
     */
    Map<String, Object> selectStatsByMemberId(@Param("memberId") String memberId);

    /**
     * 根据用户ID查询所有拥抱记录
     */
    List<HugRecord> selectByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID和时间范围查询拥抱记录
     */
    List<HugRecord> selectByUserIdAndTimeRange(@Param("userId") String userId, 
                                               @Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户各情感标签的数量
     */
    List<Map<String, Object>> selectEmotionDistribution(@Param("userId") String userId);

    /**
     * 统计用户各时间段的拥抱数量
     */
    List<Map<String, Object>> selectTimeDistribution(@Param("userId") String userId);

    /**
     * 按周统计用户的拥抱频率
     */
    List<Map<String, Object>> selectWeeklyHugCount(@Param("userId") String userId, 
                                                   @Param("weeks") Integer weeks);
}
