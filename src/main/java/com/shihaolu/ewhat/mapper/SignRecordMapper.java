package com.shihaolu.ewhat.mapper;

import com.shihaolu.ewhat.model.entity.SignRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

/**
* @author lushihao
* @description 针对表【sign_record(签到记录表)】的数据库操作Mapper
* @createDate 2025-09-06 02:21:40
* @Entity com.shihaolu.ewhat.model.entity.SignRecord
*/
public interface SignRecordMapper extends BaseMapper<SignRecord> {
    /**
     * 根据用户id和日期查询签到记录
     * @param userId
     * @param date
     * @return
     */
    @Select("SELECT * FROM sign_record WHERE userId = #{userId} AND signDate = #{date} AND isDelete = 0")
    SignRecord selectByUserIdAndDate(Long userId, Date date);

    /**
     * 获得用户最后一次签到记录
     * @param userId
     * @return
     */
    @Select("SELECT * FROM sign_record WHERE userId = #{userId} AND isDelete = 0 ORDER BY signDate DESC LIMIT 1")
    SignRecord selectLastSignRecord(Long userId);
}




