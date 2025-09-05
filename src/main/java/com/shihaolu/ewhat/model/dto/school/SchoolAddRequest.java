package com.shihaolu.ewhat.model.dto.school;

import java.io.Serializable;
import lombok.Data;

/**
 * 添加学校请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class SchoolAddRequest implements Serializable {


    private static final long serialVersionUID = 884341639164464330L;

    /**
     * 学校名称
     */
    private String name;

    /**
     * 学校代码
     */
    private String code;

}