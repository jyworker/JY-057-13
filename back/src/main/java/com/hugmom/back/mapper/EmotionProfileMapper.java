package com.hugmom.back.mapper;

import com.hugmom.back.entity.EmotionProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EmotionProfileMapper {

    int insert(EmotionProfile profile);

    int update(EmotionProfile profile);

    EmotionProfile selectByUserId(@Param("userId") String userId);

    EmotionProfile selectByProfileId(@Param("profileId") String profileId);
}
