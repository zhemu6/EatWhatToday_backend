package com.shihaolu.ewhat.model.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shihaolu.ewhat.model.entity.School;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 学校VO类
 * @author lushihao
 * @TableName school
 */
@Data
public class SchoolVO implements Serializable {


    private static final long serialVersionUID = 2794178643469192154L;

    /**
     * id
     */
    private Long id;

    /**
     * 学校名称
     */
    private String name;

    /**
     * 学校代码
     */
    private String code;



    /**
     * 封装类转对象
     */
    public static School voToObj(SchoolVO schoolVO) {
        if (schoolVO == null) {
            return null;
        }
        School school = new School();
        BeanUtils.copyProperties(schoolVO, school);
        return school;
    }

    /**
     * 对象转封装类
     */
    public static SchoolVO objToVo(School school) {
        if (school == null) {
            return null;
        }
        SchoolVO schoolVO = new SchoolVO();
        BeanUtils.copyProperties(school, schoolVO);
        return schoolVO;
    }
}