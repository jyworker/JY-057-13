package com.hugmom.back.mapper;

import com.hugmom.back.entity.MemberHugReminder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberHugReminderMapper {

    int insert(MemberHugReminder reminder);

    int update(MemberHugReminder reminder);

    MemberHugReminder selectByReminderId(@Param("reminderId") String reminderId);

    List<MemberHugReminder> selectByUserId(@Param("userId") String userId, @Param("limit") Integer limit);

    int markAsRead(@Param("reminderId") String reminderId);

    MemberHugReminder selectLatestByUserAndMember(@Param("userId") String userId, @Param("memberId") String memberId);
}
