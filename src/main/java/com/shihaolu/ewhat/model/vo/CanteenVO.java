package com.shihaolu.ewhat.model.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shihaolu.ewhat.model.entity.Canteen;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 学校VO类
 *
 * @author lushihao
 */
@Data
public class CanteenVO implements Serializable {


    private static final long serialVersionUID = 6701486886530786528L;
    /**
     * id
     */
    private Long id;

    /**
     * 所属学校ID
     */
    private Long schoolId;

    /**
     * 食堂名称
     */
    private String name;

    /**
     * 食堂描述
     */
    private String description;

    /**
     * 食堂位置
     */
    private String location;

    /**
     * 营业时间
     */
    private String openingHours;


    /**
     * 封装类转对象
     */
    public static Canteen voToObj(CanteenVO canteenVO) {
        if (canteenVO == null) {
            return null;
        }
        Canteen canteen = new Canteen();
        BeanUtils.copyProperties(canteenVO, canteen);
        return canteen;
    }

    /**
     * 对象转封装类
     */
    public static CanteenVO objToVo(Canteen canteen) {
        if (canteen == null) {
            return null;
        }
        CanteenVO canteenVO = new CanteenVO();
        BeanUtils.copyProperties(canteen, canteenVO);
        return canteenVO;
    }
}