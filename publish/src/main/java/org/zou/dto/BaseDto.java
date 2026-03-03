package org.zou.dto;

import lombok.Data;

@Data
public class BaseDto {
    private Long page;

    private Long pageSize;

    private Long userId;

    private String status;


}
