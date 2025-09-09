// ExchangeOrderUpdateRequest.java
package com.shihaolu.ewhat.model.dto.exchangeorder;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author lushihao
 */
@Data
public class ExchangeOrderUpdateRequest implements Serializable {

    private static final long serialVersionUID = -2990880681581932172L;

    private Long id;

    private Integer status;

}