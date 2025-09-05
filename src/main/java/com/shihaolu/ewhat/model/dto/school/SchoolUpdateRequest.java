package com.shihaolu.ewhat.model.dto.school;

import lombok.Data;

import java.io.Serializable;

/**
 * 添加学校请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class SchoolUpdateRequest implements Serializable {

    private static final long serialVersionUID = -276548852666749520L;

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
     * 状态：1-启用，0-禁用
     */
    private Integer status;


}