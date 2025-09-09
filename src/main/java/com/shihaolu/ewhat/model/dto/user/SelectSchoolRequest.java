package com.shihaolu.ewhat.model.dto.user;

import lombok.Data;
import java.io.Serializable;

/**
 * 选择学校请求
 */
@Data
public class SelectSchoolRequest implements Serializable {

    /**
     * 学校ID
     */
    private Long id;

    private static final long serialVersionUID = 1L;
}